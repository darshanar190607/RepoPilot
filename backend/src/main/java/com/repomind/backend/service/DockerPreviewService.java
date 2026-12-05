package com.repomind.backend.service;

import com.repomind.backend.dto.PreviewStatusResponse;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.ServerSocket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * Manages isolated Docker containers for live repository previews.
 */
@Service
public class DockerPreviewService {

    private record PreviewSession(
            String id,
            String repoUrl,
            String previewUrl,
            String containerName,
            String framework,
            Path workspaceDir
    ) {}

    private final Map<String, PreviewSession> sessions = new ConcurrentHashMap<>();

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
            int cloneExit = runCommand(List.of("git", "clone", "--depth", "1", repoUrl, tempDir.toString()), 60);
            if (cloneExit != 0) {
                deleteDirectory(tempDir);
                return new PreviewStatusResponse(
                        id, repoUrl, null, "FAILED", "Unknown",
                        "Failed to clone GitHub repository."
                );
            }

            int hostPort = findFreePort();
            String framework;
            List<String> dockerCmd;

            if (Files.exists(tempDir.resolve("package.json"))) {
                framework = "Node / React / Vite";
                dockerCmd = List.of(
                        "docker", "run", "-d", "--rm",
                        "--name", containerName,
                        "--memory=512m", "--cpus=1", "--pids-limit=128",
                        "--security-opt=no-new-privileges",
                        "-p", hostPort + ":5173",
                        "-v", tempDir.toAbsolutePath() + ":/app",
                        "-w", "/app",
                        "node:20-alpine",
                        "sh", "-c", "npm install --no-audit --no-fund && (npm run dev -- --host 0.0.0.0 --port 5173 || npm start)"
                );
            } else if (Files.exists(tempDir.resolve("index.html"))) {
                framework = "Static HTML";
                dockerCmd = List.of(
                        "docker", "run", "-d", "--rm",
                        "--name", containerName,
                        "--memory=256m", "--cpus=0.5", "--pids-limit=64",
                        "--cap-drop=ALL", "--security-opt=no-new-privileges",
                        "-p", hostPort + ":80",
                        "-v", tempDir.toAbsolutePath() + ":/usr/share/nginx/html:ro",
                        "nginx:alpine"
                );
            } else {
                deleteDirectory(tempDir);
                return new PreviewStatusResponse(
                        id, repoUrl, null, "UNSUPPORTED", "Backend / Library",
                        "Repository does not contain package.json or index.html for web preview."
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

            return new PreviewStatusResponse(
                    id, repoUrl, previewUrl, "RUNNING", framework,
                    "Isolated Docker container started."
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
        return new PreviewStatusResponse(
                session.id(),
                session.repoUrl(),
                session.previewUrl(),
                running ? "RUNNING" : "STOPPED",
                session.framework(),
                running ? "Container is running." : "Container has stopped."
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
        return new PreviewStatusResponse(
                session.id(),
                session.repoUrl(),
                null,
                "STOPPED",
                session.framework(),
                "Container stopped and workspace cleaned up."
        );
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
            return runCommand(List.of("docker", "inspect", "-f", "{{.State.Running}}", containerName), 10) == 0;
        } catch (Exception e) {
            return false;
        }
    }

    private int findFreePort() throws IOException {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        }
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
