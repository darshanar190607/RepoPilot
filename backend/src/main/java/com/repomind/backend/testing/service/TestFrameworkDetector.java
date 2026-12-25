package com.repomind.backend.testing.service;

import com.repomind.backend.dto.RepositoryFileDto;
import com.repomind.backend.service.GitHubClientService;
import com.repomind.backend.service.GitHubClientService.GitHubTreeResult;
import com.repomind.backend.testing.dto.FrameworkDetectionResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Automatically detects the testing framework, language, project root,
 * and test files in a GitHub repository.
 */
@Service
@RequiredArgsConstructor
public class TestFrameworkDetector {

    private static final long MAX_MANIFEST_BYTES = 150L * 1024L;

    private final GitHubClientService gitHubClientService;

    public List<String> getSupportedFrameworks() {
        return List.of("JUnit (Java / Maven)", "Vitest (JavaScript / React)", "Jest (JavaScript / Node)", "Pytest (Python)");
    }

    public FrameworkDetectionResponse detect(String repoUrl, String requestedBranch) {
        GitHubTreeResult tree = gitHubClientService.fetchRepositoryTree(repoUrl, requestedBranch);
        String fullRepoName = tree.owner() + "/" + tree.repository();
        List<RepositoryFileDto> files = tree.files();

        // 1. Check Java / Maven (JUnit)
        Optional<RepositoryFileDto> pomFile = findManifest(files, "pom.xml");
        if (pomFile.isPresent()) {
            String projectDir = parentDir(pomFile.get().path());
            List<String> javaTests = findTestFiles(files, projectDir, "java");
            return new FrameworkDetectionResponse(
                    fullRepoName, repoUrl, tree.branch(),
                    "JUnit", "Java / Spring Boot", projectDir, javaTests, true,
                    "Detected Maven project with JUnit (" + javaTests.size() + " test files)."
            );
        }

        // 2. Check Node / React (Vitest or Jest)
        Optional<RepositoryFileDto> pkgFile = findManifest(files, "package.json");
        if (pkgFile.isPresent()) {
            String projectDir = parentDir(pkgFile.get().path());
            String pkgContent = pkgFile.get().sha() != null
                    ? gitHubClientService.getFileContent(tree.owner(), tree.repository(), pkgFile.get().sha(), MAX_MANIFEST_BYTES).orElse("")
                    : "";
            String lowerPkg = pkgContent.toLowerCase(Locale.ROOT);
            List<String> jsTests = findTestFiles(files, projectDir, "js");

            String framework = lowerPkg.contains("\"vitest\"") ? "Vitest" : "Jest";
            boolean hasTestScript = lowerPkg.contains("\"test\"") || lowerPkg.contains("\"vitest\"") || lowerPkg.contains("\"jest\"");
            String language = (lowerPkg.contains("\"react\"") || lowerPkg.contains("\"vite\""))
                    ? "React / JavaScript"
                    : "Node.js / JavaScript";

            return new FrameworkDetectionResponse(
                    fullRepoName, repoUrl, tree.branch(),
                    framework, language, projectDir, jsTests, hasTestScript || !jsTests.isEmpty(),
                    hasTestScript || !jsTests.isEmpty()
                            ? "Detected " + language + " project configured for " + framework + "."
                            : "Detected package.json, but no test script or test files were found."
            );
        }

        // 3. Check Python (Pytest)
        Optional<RepositoryFileDto> reqFile = findManifest(files, "requirements.txt")
                .or(() -> findManifest(files, "pyproject.toml"));
        List<String> pyTests = findTestFiles(files, "", "py");
        if (reqFile.isPresent() || !pyTests.isEmpty()) {
            String projectDir = reqFile.map(f -> parentDir(f.path())).orElse("");
            return new FrameworkDetectionResponse(
                    fullRepoName, repoUrl, tree.branch(),
                    "Pytest", "Python", projectDir, pyTests, true,
                    "Detected Python project with Pytest (" + pyTests.size() + " test files)."
            );
        }

        return new FrameworkDetectionResponse(
                fullRepoName, repoUrl, tree.branch(),
                "Unknown", "Unknown", "", List.of(), false,
                "No supported testing framework (JUnit, Vitest, Jest, Pytest) was detected."
        );
    }

    private Optional<RepositoryFileDto> findManifest(List<RepositoryFileDto> files, String filename) {
        return files.stream()
                .filter(f -> "blob".equals(f.type()) && f.path() != null)
                .filter(f -> !f.path().contains("node_modules/") && !f.path().contains("target/"))
                .filter(f -> {
                    String p = f.path();
                    String name = p.contains("/") ? p.substring(p.lastIndexOf('/') + 1) : p;
                    return name.equalsIgnoreCase(filename);
                })
                .min((a, b) -> Integer.compare(a.path().length(), b.path().length()));
    }

    private List<String> findTestFiles(List<RepositoryFileDto> files, String projectDir, String kind) {
        List<String> result = new ArrayList<>();
        String prefix = projectDir.isEmpty() ? "" : projectDir + "/";
        for (RepositoryFileDto file : files) {
            if (!"blob".equals(file.type()) || file.path() == null) {
                continue;
            }
            String p = file.path();
            if (!prefix.isEmpty() && !p.startsWith(prefix)) {
                continue;
            }
            if (p.contains("node_modules/") || p.contains("target/") || p.contains("dist/")) {
                continue;
            }
            String lower = p.toLowerCase(Locale.ROOT);
            boolean match = switch (kind) {
                case "java" -> lower.endsWith("test.java") || lower.endsWith("tests.java") || lower.endsWith("it.java");
                case "js" -> lower.endsWith(".test.js") || lower.endsWith(".spec.js")
                        || lower.endsWith(".test.jsx") || lower.endsWith(".spec.jsx")
                        || lower.endsWith(".test.ts") || lower.endsWith(".spec.ts")
                        || lower.endsWith(".test.tsx") || lower.endsWith(".spec.tsx");
                case "py" -> (lower.contains("test_") && lower.endsWith(".py")) || lower.endsWith("_test.py");
                default -> false;
            };
            if (match) {
                result.add(p);
            }
        }
        return result;
    }

    private String parentDir(String path) {
        int idx = path.lastIndexOf('/');
        return idx >= 0 ? path.substring(0, idx) : "";
    }
}
