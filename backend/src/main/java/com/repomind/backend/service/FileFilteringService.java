package com.repomind.backend.service;

import com.repomind.backend.dto.RepositoryFileDto;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Filters out noisy directories, lockfiles, binaries, real .env secrets, and oversized files,
 * while prioritizing high-signal project, infrastructure, backend, and frontend files.
 */
@Service
public class FileFilteringService {

    public static final long MAX_FILE_SIZE_BYTES = 200L * 1024L;
    static final int MAX_RETAINED_FILES = 500;

    private static final Set<String> EXCLUDED_DIRECTORIES = Set.of(
            ".git",
            ".idea",
            ".vscode",
            "node_modules",
            "target",
            "build",
            "dist",
            "out",
            "vendor",
            "__pycache__",
            ".next",
            ".venv",
            "venv",
            "coverage"
    );

    private static final Set<String> EXCLUDED_FILES = Set.of(
            "package-lock.json",
            "yarn.lock",
            "pnpm-lock.yaml",
            "poetry.lock",
            "cargo.lock",
            "composer.lock",
            "gradle.lockfile"
    );

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "java", "py", "js", "jsx", "ts", "tsx",
            "html", "css", "scss",
            "json", "xml", "yaml", "yml",
            "properties", "md", "sql",
            "go", "rs", "c", "cpp", "h", "hpp",
            "cs", "php", "rb", "kt", "swift",
            "sh", "dockerfile", "tf", "toml"
    );

    private static final Set<String> ALLOWED_SPECIAL_FILES = Set.of(
            "dockerfile",
            "makefile",
            "jenkinsfile",
            ".gitignore",
            ".dockerignore",
            ".env.example",
            ".env.sample"
    );

    private static final Set<String> HIGH_PRIORITY_FILENAMES = Set.of(
            "readme.md",
            "pom.xml",
            "build.gradle",
            "build.gradle.kts",
            "package.json",
            "requirements.txt",
            "pyproject.toml",
            "dockerfile",
            "docker-compose.yml",
            "docker-compose.yaml",
            "main.tf",
            "variables.tf"
    );

    public List<RepositoryFileDto> filterFiles(List<RepositoryFileDto> files) {
        return files.stream()
                .filter(this::isUsefulFile)
                .sorted(Comparator.comparingInt(this::priorityScore).reversed()
                        .thenComparing(RepositoryFileDto::path))
                .limit(MAX_RETAINED_FILES)
                .toList();
    }

    private boolean isUsefulFile(RepositoryFileDto file) {
        if (!"blob".equals(file.type())) {
            return false;
        }
        if (file.path() == null || file.path().isBlank()) {
            return false;
        }
        if (file.size() <= 0 || file.size() > MAX_FILE_SIZE_BYTES) {
            return false;
        }

        String path = file.path().toLowerCase(Locale.ROOT);
        String fileName = path.substring(path.lastIndexOf('/') + 1);

        if (EXCLUDED_FILES.contains(fileName)) {
            return false;
        }

        if (fileName.equals(".env")
                || fileName.endsWith(".pem")
                || fileName.endsWith(".key")
                || fileName.contains("secret")
                || fileName.contains("credentials")) {
            return false;
        }

        String[] pathParts = path.split("/");
        for (String part : pathParts) {
            if (EXCLUDED_DIRECTORIES.contains(part)) {
                return false;
            }
        }

        if (ALLOWED_SPECIAL_FILES.contains(fileName)) {
            return true;
        }

        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex == -1) {
            return false;
        }

        String extension = fileName.substring(dotIndex + 1);
        return ALLOWED_EXTENSIONS.contains(extension);
    }

    int priorityScore(RepositoryFileDto file) {
        String normalizedPath = file.path().toLowerCase(Locale.ROOT);
        String filename = normalizedPath.contains("/")
                ? normalizedPath.substring(normalizedPath.lastIndexOf('/') + 1)
                : normalizedPath;

        if (HIGH_PRIORITY_FILENAMES.contains(filename)) {
            return 100;
        }
        if (normalizedPath.startsWith(".github/workflows/")
                && (filename.endsWith(".yml") || filename.endsWith(".yaml"))) {
            return 95;
        }
        if (normalizedPath.contains("controller")
                || normalizedPath.contains("service")
                || normalizedPath.contains("repository")) {
            return 80;
        }
        if (normalizedPath.contains("/routes/")
                || normalizedPath.startsWith("routes/")
                || normalizedPath.contains("/components/")
                || normalizedPath.startsWith("components/")) {
            return 75;
        }
        if (normalizedPath.startsWith("src/") || normalizedPath.contains("/src/")) {
            return 50;
        }
        return 25;
    }
}
