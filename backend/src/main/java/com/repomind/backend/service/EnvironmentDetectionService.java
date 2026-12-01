package com.repomind.backend.service;

import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Detects technologies and frameworks in a repository using marker configuration files.
 */
@Service
public class EnvironmentDetectionService {

    public Map<String, List<String>> detect(List<String> filePaths) {
        Set<String> paths = new HashSet<>();
        filePaths.forEach(path -> paths.add(path.toLowerCase(Locale.ROOT)));

        Map<String, List<String>> result = new LinkedHashMap<>();

        addIfExists(paths, result, "Java",
                "pom.xml", "build.gradle", "build.gradle.kts");

        addIfExists(paths, result, "Python",
                "requirements.txt", "pyproject.toml", "setup.py", "manage.py");

        addIfExists(paths, result, "Node.js",
                "package.json");

        addIfExists(paths, result, "React",
                "package.json", "vite.config.js", "vite.config.ts");

        addIfExists(paths, result, "Next.js",
                "next.config.js", "next.config.ts", "next.config.mjs");

        addIfExists(paths, result, "Docker",
                "dockerfile", "docker-compose.yml", "compose.yaml", "compose.yml");

        addIfExists(paths, result, "Go",
                "go.mod");

        addIfExists(paths, result, "Rust",
                "cargo.toml");

        addIfExists(paths, result, "Terraform",
                "main.tf");

        return result;
    }

    private void addIfExists(
            Set<String> paths,
            Map<String, List<String>> result,
            String technology,
            String... markers
    ) {
        List<String> matched = Arrays.stream(markers)
                .filter(paths::contains)
                .toList();

        if (!matched.isEmpty()) {
            result.put(technology, matched);
        }
    }
}
