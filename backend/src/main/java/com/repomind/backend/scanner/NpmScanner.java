package com.repomind.backend.scanner;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Extracts npm dependencies from {@code package-lock.json} (preferred for exact versions)
 * and {@code package.json}.
 */
@Component
public class NpmScanner {

    private static final String ECOSYSTEM = "npm";
    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<ParsedDependency> parsePackageLock(String filePath, String content) {
        Map<String, ParsedDependency> deps = new LinkedHashMap<>();
        try {
            JsonNode root = objectMapper.readTree(content);
            // npm lockfile v2/v3 ("packages")
            JsonNode packages = root.path("packages");
            if (packages.isObject()) {
                Iterator<Map.Entry<String, JsonNode>> fields = packages.fields();
                while (fields.hasNext()) {
                    Map.Entry<String, JsonNode> entry = fields.next();
                    String key = entry.getKey();
                    if (key == null || key.isBlank()) {
                        continue; // root package ""
                    }
                    String pkgName = extractNodeModulesName(key);
                    String version = entry.getValue().path("version").asText("");
                    if (!pkgName.isBlank() && !version.isBlank()) {
                        deps.putIfAbsent(pkgName + "@" + version,
                                new ParsedDependency(pkgName, version, ECOSYSTEM, filePath));
                    }
                }
            }
            // npm lockfile v1 ("dependencies")
            if (deps.isEmpty() && root.path("dependencies").isObject()) {
                collectLockV1Deps(root.path("dependencies"), filePath, deps);
            }
        } catch (Exception ignored) {
            // Malformed lockfile should not abort the scan
        }
        return new ArrayList<>(deps.values());
    }

    public List<ParsedDependency> parsePackageJson(String filePath, String content) {
        Map<String, ParsedDependency> deps = new LinkedHashMap<>();
        try {
            JsonNode root = objectMapper.readTree(content);
            readDepObject(root.path("dependencies"), filePath, deps);
            readDepObject(root.path("devDependencies"), filePath, deps);
        } catch (Exception ignored) {
            // Malformed package.json should not abort the scan
        }
        return new ArrayList<>(deps.values());
    }

    private void collectLockV1Deps(JsonNode dependenciesNode, String filePath, Map<String, ParsedDependency> deps) {
        Iterator<Map.Entry<String, JsonNode>> fields = dependenciesNode.fields();
        while (fields.hasNext()) {
            Map.Entry<String, JsonNode> entry = fields.next();
            String pkgName = entry.getKey();
            String version = entry.getValue().path("version").asText("");
            if (!pkgName.isBlank() && !version.isBlank()) {
                deps.putIfAbsent(pkgName + "@" + version,
                        new ParsedDependency(pkgName, version, ECOSYSTEM, filePath));
            }
            if (entry.getValue().path("dependencies").isObject()) {
                collectLockV1Deps(entry.getValue().path("dependencies"), filePath, deps);
            }
        }
    }

    private void readDepObject(JsonNode node, String filePath, Map<String, ParsedDependency> deps) {
        if (!node.isObject()) {
            return;
        }
        Iterator<Map.Entry<String, JsonNode>> fields = node.fields();
        while (fields.hasNext()) {
            Map.Entry<String, JsonNode> entry = fields.next();
            String name = entry.getKey();
            String rawVersion = entry.getValue().asText("");
            String normalized = normalizeSemver(rawVersion);
            if (!name.isBlank() && normalized != null) {
                deps.putIfAbsent(name + "@" + normalized,
                        new ParsedDependency(name, normalized, ECOSYSTEM, filePath));
            }
        }
    }

    private String extractNodeModulesName(String key) {
        int idx = key.lastIndexOf("node_modules/");
        if (idx >= 0) {
            return key.substring(idx + "node_modules/".length());
        }
        return key;
    }

    static String normalizeSemver(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.startsWith("workspace:") || trimmed.startsWith("file:")
                || trimmed.startsWith("git+") || trimmed.startsWith("http")
                || "*".equals(trimmed) || "latest".equalsIgnoreCase(trimmed)) {
            return null;
        }
        String cleaned = trimmed.replaceFirst("^[\\^~>=<v\\s]+", "");
        int spaceIdx = cleaned.indexOf(' ');
        if (spaceIdx > 0) {
            cleaned = cleaned.substring(0, spaceIdx);
        }
        return cleaned.matches("\\d+\\.\\d+(\\.\\d+)?([.-][0-9A-Za-z.]+)?") ? cleaned : null;
    }
}
