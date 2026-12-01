package com.repomind.backend.service;

import com.repomind.backend.dto.RepositoryFileDto;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Filters and prioritizes repository files for LLM analysis by excluding noisy
 * directories, binary/lock/oversized files, and non-source extensions, while
 * ranking high-signal project, infrastructure, backend, and frontend files first.
 */
@Service
public class FileFilteringService {

    static final long MAX_FILE_SIZE_BYTES = 262_144L; // 256 KB
    static final int MAX_RETAINED_FILES = 500;

    private static final Set<String> IGNORED_DIRECTORIES = Set.of(
            ".git", "node_modules", "target", "build", "dist", ".next",
            "coverage", "vendor", "__pycache__", ".idea", ".vscode",
            ".gradle", ".mvn", ".venv", "venv", ".nuxt", "out"
    );

    private static final Set<String> IGNORED_FILENAMES = Set.of(
            "package-lock.json", "yarn.lock", "pnpm-lock.yaml",
            "cargo.lock", "gemfile.lock", "poetry.lock", "composer.lock",
            ".ds_store", "thumbs.db"
    );

    private static final Set<String> IGNORED_EXTENSIONS = Set.of(
            ".lock", ".png", ".jpg", ".jpeg", ".gif", ".pdf", ".zip", ".jar", ".class", ".exe",
            ".svg", ".ico", ".webp", ".bmp", ".tar", ".gz", ".rar", ".7z",
            ".war", ".ear", ".pyc", ".o", ".so", ".dll", ".dylib",
            ".woff", ".woff2", ".ttf", ".eot", ".otf",
            ".mp3", ".mp4", ".wav", ".avi", ".mov",
            ".min.js", ".min.css", ".map", ".bin"
    );

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            ".java", ".kt", ".kts", ".groovy", ".scala",
            ".js", ".jsx", ".ts", ".tsx", ".mjs", ".cjs", ".vue", ".svelte",
            ".py", ".go", ".rs", ".rb", ".php", ".cs", ".cpp", ".c", ".h", ".hpp",
            ".html", ".css", ".scss", ".sass", ".less",
            ".sql", ".graphql", ".gql", ".proto",
            ".tf", ".tfvars", ".yml", ".yaml", ".json", ".toml", ".xml", ".properties",
            ".md", ".txt", ".sh", ".bash"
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
                .filter(this::isRetainable)
                .sorted(Comparator.comparingInt(this::priorityScore).reversed()
                        .thenComparing(RepositoryFileDto::path))
                .limit(MAX_RETAINED_FILES)
                .toList();
    }

    private boolean isRetainable(RepositoryFileDto file) {
        if (!"blob".equals(file.type())) {
            return false;
        }
        if (file.size() > MAX_FILE_SIZE_BYTES) {
            return false;
        }
        if (file.path() == null || file.path().isBlank()) {
            return false;
        }

        String normalizedPath = file.path().toLowerCase(Locale.ROOT);
        String[] segments = normalizedPath.split("/");
        for (int i = 0; i < segments.length - 1; i++) {
            if (IGNORED_DIRECTORIES.contains(segments[i])) {
                return false;
            }
        }

        String filename = segments[segments.length - 1];
        if (IGNORED_FILENAMES.contains(filename)) {
            return false;
        }

        for (String ext : IGNORED_EXTENSIONS) {
            if (filename.endsWith(ext)) {
                return false;
            }
        }

        return isAllowedFileType(filename);
    }

    private boolean isAllowedFileType(String filename) {
        if (HIGH_PRIORITY_FILENAMES.contains(filename)) {
            return true;
        }
        int dotIndex = filename.lastIndexOf('.');
        if (dotIndex < 0) {
            return false;
        }
        String extension = filename.substring(dotIndex);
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
