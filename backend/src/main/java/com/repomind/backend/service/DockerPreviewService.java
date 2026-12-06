package com.repomind.backend.service;

import com.repomind.backend.dto.PreviewStatusResponse;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.ServerSocket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Manages isolated Docker containers for live repository previews with resource limits,
 * automatic timeout cleanup, and execution history persistence.
 */
@Service
public class DockerPreviewService {

    private static final long MAX_PREVIEW_LIFETIME_MINUTES = 15;

    private record PreviewSession(
            String id,
            String repoUrl,
            String previewUrl,
            String containerName,
            String framework,
            Path workspaceDir
    ) {}

    private final Map<String, PreviewSession> sessions = new ConcurrentHashMap<>();
    private final ScheduledExecutorService cleanupScheduler = Executors.newScheduledThreadPool(1);
    private final JdbcTemplate jdbcTemplate;

    public DockerPreviewService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    void initTable() {
        try {
            jdbcTemplate.execute("""
                    CREATE TABLE IF NOT EXISTS app.preview_executions (
                        id VARCHAR(64) PRIMARY KEY,
                        repo_url TEXT NOT NULL,
                        framework VARCHAR(64),
                        preview_url TEXT,
                        status VARCHAR(32) NOT NULL,
                        created_at TIMESTAMPTZ DEFAULT NOW(),
                        stopped_at TIMESTAMPTZ
                    )
                    """);
        } catch (Exception ignored) {
            // Non-fatal if DB permissions restrict DDL
        }
    }

    @PreDestroy
    void shutdownAll() {
        sessions.keySet().forEach(this::stopPreview);
        cleanupScheduler.shutdownNow();
    }

    public PreviewStatusResponse startPreview(String repoUrl) {
        String id = UUID.randomUUID().toString().substring(0, 8);
        String containerName = "repomind-preview-" + id;
        Path tempDir = null;

        try {
            if (!isDockerAvailable()) {
                return new PreviewStatusResponse(
                        id, repoUrl, null, "FAILED", "Unknown",
                        "Docker daemon is not running. Start Docker Desktop to launch live previews."
                );
            }

            tempDir = Files.createTempDirectory("repomind-preview-" + id + "-");
            CommandResult cloneResult = runCommandWithOutput(
                    List.of("git", "clone", "--depth", "1", repoUrl, tempDir.toString()),
                    180
            );
            if (cloneResult.exitCode() != 0) {
                deleteDirectory(tempDir);
                String detail = cloneResult.output().isBlank()
                        ? ""
                        : " (" + cloneResult.output().replaceAll("\\s+", " ") + ")";
                return new PreviewStatusResponse(
                        id, repoUrl, null, "FAILED", "Unknown",
                        "Failed to clone GitHub repository." + detail
                );
            }

            Optional<Path> nodeProjectDir = findProjectFileDir(tempDir, "package.json");
            Optional<Path> staticDir = findProjectFileDir(tempDir, "index.html");

            int hostPort = findFreePort();
            String framework;
            List<String> dockerCmd;

            if (nodeProjectDir.isPresent()) {
                Path appDir = nodeProjectDir.get();
                framework = "Node / React / Vite";
                String pkgJson = Files.readString(appDir.resolve("package.json"));
                String runCmd;
                if (pkgJson.contains("\"next\"")) {
                    framework = "Next.js";
                    runCmd = "npm install --no-audit --no-fund && npx next dev -H 0.0.0.0 -p 5173";
                } else if (pkgJson.contains("\"dev\"")) {
                    runCmd = "npm install --no-audit --no-fund && npm run dev -- --host 0.0.0.0 --port 5173";
                } else {
                    runCmd = "npm install --no-audit --no-fund && npm start";
                }

                dockerCmd = List.of(
                        "docker", "run", "-d",
                        "--name", containerName,
                        "--memory=1024m", "--cpus=1", "--pids-limit=256",
                        "--security-opt=no-new-privileges",
                        "-e", "PORT=5173",
                        "-e", "HOST=0.0.0.0",
                        "-e", "BROWSER=none",
                        "-p", hostPort + ":5173",
                        "-v", appDir.toAbsolutePath() + ":/app",
                        "-w", "/app",
                        "node:20-alpine",
                        "sh", "-c", runCmd
                );
            } else if (staticDir.isPresent()) {
                Path webDir = staticDir.get();
                framework = "Static HTML";
                dockerCmd = List.of(
                        "docker", "run", "-d",
                        "--name", containerName,
                        "--memory=256m", "--cpus=0.5", "--pids-limit=64",
                        "--network=none",
                        "--security-opt=no-new-privileges",
                        "-p", hostPort + ":80",
                        "-v", webDir.toAbsolutePath() + ":/usr/share/nginx/html:ro",
                        "nginx:alpine"
                );
            } else {
                deleteDirectory(tempDir);
                return new PreviewStatusResponse(
                        id, repoUrl, null, "UNSUPPORTED", "Backend / Library",
                        "Repository does not contain package.json or index.html (at root or subfolders) for web preview."
                );
            }

            int runExit = runCommand(dockerCmd, 60);
            if (runExit != 0) {
                deleteDirectory(tempDir);
                return new PreviewStatusResponse(
                        id, repoUrl, null, "FAILED", framework,
                        "Failed to start isolated Docker container."
                );
            }

            String previewUrl = "http://localhost:" + hostPort;
            PreviewSession session = new PreviewSession(id, repoUrl, previewUrl, containerName, framework, tempDir);
            sessions.put(id, session);
            persistExecutionStart(id, repoUrl, framework, previewUrl);

            cleanupScheduler.schedule(
                    () -> stopPreview(id),
                    MAX_PREVIEW_LIFETIME_MINUTES,
                    TimeUnit.MINUTES
            );

            return new PreviewStatusResponse(
                    id, repoUrl, previewUrl, "RUNNING", framework,
                    "Isolated Docker container started (installing dependencies & booting app — auto-stops in 15 min)."
            );
        } catch (Exception ex) {
            if (tempDir != null) {
                deleteDirectory(tempDir);
            }
            return new PreviewStatusResponse(
                    id, repoUrl, null, "FAILED", "Unknown",
                    "Preview startup error: " + ex.getMessage()
            );
        }
    }

    public PreviewStatusResponse getStatus(String previewId) {
        PreviewSession session = sessions.get(previewId);
        if (session == null) {
            return new PreviewStatusResponse(previewId, null, null, "STOPPED", null, "Preview session not found.");
        }
        boolean running = isContainerRunning(session.containerName());
        String message = running
                ? "Container is running."
                : "Container stopped. " + getContainerTailLogs(session.containerName());
        return new PreviewStatusResponse(
                session.id(),
                session.repoUrl(),
                session.previewUrl(),
                running ? "RUNNING" : "STOPPED",
                session.framework(),
                message
        );
    }

    public PreviewStatusResponse stopPreview(String previewId) {
        PreviewSession session = sessions.remove(previewId);
        if (session == null) {
            return new PreviewStatusResponse(previewId, null, null, "STOPPED", null, "Preview already stopped.");
        }
        try {
            runCommand(List.of("docker", "rm", "-f", session.containerName()), 20);
        } catch (Exception ignored) {
        }
        deleteDirectory(session.workspaceDir());
        persistExecutionStop(previewId);
        return new PreviewStatusResponse(
                session.id(),
                session.repoUrl(),
                null,
                "STOPPED",
                session.framework(),
                "Container stopped and workspace cleaned up."
        );
    }

    public List<Map<String, Object>> getExecutionHistory() {
        try {
            return jdbcTemplate.queryForList(
                    "SELECT id, repo_url, framework, preview_url, status, created_at, stopped_at " +
                    "FROM app.preview_executions ORDER BY created_at DESC LIMIT 20"
            );
        } catch (Exception e) {
            return List.of();
        }
    }

    private void persistExecutionStart(String id, String repoUrl, String framework, String previewUrl) {
        try {
            jdbcTemplate.update(
                    "INSERT INTO app.preview_executions (id, repo_url, framework, preview_url, status) VALUES (?, ?, ?, ?, 'RUNNING')",
                    id, repoUrl, framework, previewUrl
            );
        } catch (Exception ignored) {
        }
    }

    private void persistExecutionStop(String id) {
        try {
            jdbcTemplate.update(
                    "UPDATE app.preview_executions SET status = 'STOPPED', stopped_at = NOW() WHERE id = ?",
                    id
            );
        } catch (Exception ignored) {
        }
    }

    private Optional<Path> findProjectFileDir(Path root, String filename) {
        if (Files.exists(root.resolve(filename))) {
            return Optional.of(root);
        }
        try (var stream = Files.walk(root, 2)) {
            return stream
                    .filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().equals(filename))
                    .filter(p -> !p.toString().contains("node_modules"))
                    .map(Path::getParent)
                    .findFirst();
        } catch (IOException e) {
            return Optional.empty();
        }
    }

    private boolean isDockerAvailable() {
        try {
            return runCommand(List.of("docker", "info"), 10) == 0;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isContainerRunning(String containerName) {
        try {
            ProcessBuilder pb = new ProcessBuilder("docker", "inspect", "-f", "{{.State.Running}}", containerName);
            pb.redirectErrorStream(true);
            Process process = pb.start();
            String output = new String(process.getInputStream().readAllBytes()).trim();
            process.waitFor(10, TimeUnit.SECONDS);
            return "true".equalsIgnoreCase(output);
        } catch (Exception e) {
            return false;
        }
    }

    private String getContainerTailLogs(String containerName) {
        try {
            ProcessBuilder pb = new ProcessBuilder("docker", "logs", "--tail", "8", containerName);
            pb.redirectErrorStream(true);
            Process process = pb.start();
            String output = new String(process.getInputStream().readAllBytes()).trim();
            process.waitFor(10, TimeUnit.SECONDS);
            return output.isBlank() ? "" : "Logs: " + output.replaceAll("\\s+", " ");
        } catch (Exception e) {
            return "";
        }
    }

    private int findFreePort() throws IOException {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        }
    }

    private record CommandResult(int exitCode, String output) {}

    private CommandResult runCommandWithOutput(List<String> command, int timeoutSeconds)
            throws IOException, InterruptedException {
        ProcessBuilder pb = new ProcessBuilder(command);
        pb.redirectErrorStream(true);
        Process process = pb.start();
        String output = new String(process.getInputStream().readAllBytes()).trim();
        boolean finished = process.waitFor(timeoutSeconds, TimeUnit.SECONDS);
        if (!finished) {
            process.destroyForcibly();
            return new CommandResult(1, "Timed out after " + timeoutSeconds + "s. " + output);
        }
        return new CommandResult(process.exitValue(), output);
    }

    private int runCommand(List<String> command, int timeoutSeconds) throws IOException, InterruptedException {
        ProcessBuilder pb = new ProcessBuilder(command);
        pb.redirectErrorStream(true);
        Process process = pb.start();
        boolean finished = process.waitFor(timeoutSeconds, TimeUnit.SECONDS);
        if (!finished) {
            process.destroyForcibly();
            return 1;
        }
        return process.exitValue();
    }

    private void deleteDirectory(Path dir) {
        if (dir == null || !Files.exists(dir)) return;
        try (var stream = Files.walk(dir)) {
            stream.sorted(Comparator.reverseOrder())
                    .map(Path::toFile)
                    .forEach(java.io.File::delete);
        } catch (IOException ignored) {
        }
    }
}
