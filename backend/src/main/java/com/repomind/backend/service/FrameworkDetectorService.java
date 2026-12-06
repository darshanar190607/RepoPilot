package com.repomind.backend.service;

import com.repomind.backend.dto.FrameworkResponse;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Detects project framework and preview support from repository file paths.
 */
@Service
public class FrameworkDetectorService {

    public String detectFramework(List<String> files) {
        if (files == null || files.isEmpty()) {
            return "UNKNOWN";
        }
        if (hasAnyFile(files, "vite.config.js", "vite.config.ts", "vite.config.mjs")) {
            return "REACT_VITE";
        }
        if (hasAnyFile(files, "next.config.js", "next.config.mjs", "next.config.ts")) {
            return "NEXT_JS";
        }
        if (hasAnyFile(files, "pom.xml")) {
            return "JAVA_MAVEN";
        }
        if (hasAnyFile(files, "requirements.txt")) {
            return "PYTHON";
        }
        if (hasAnyFile(files, "package.json")) {
            return "NODE_JS";
        }
        return "UNKNOWN";
    }

    public FrameworkResponse detect(List<String> files) {
        String framework = detectFramework(files);
        return switch (framework) {
            case "REACT_VITE" -> new FrameworkResponse("REACT_VITE", "NODE", true, true);
            case "NODE_JS" -> new FrameworkResponse("NODE_JS", "NODE", true, true);
            case "NEXT_JS" -> new FrameworkResponse("NEXT_JS", "NODE", true, false);
            case "JAVA_MAVEN" -> new FrameworkResponse("JAVA_MAVEN", "JAVA", true, false);
            case "PYTHON" -> new FrameworkResponse("PYTHON", "PYTHON", true, false);
            default -> new FrameworkResponse("UNKNOWN", "UNKNOWN", false, false);
        };
    }

    private boolean hasAnyFile(List<String> files, String... candidates) {
        for (String candidate : candidates) {
            for (String file : files) {
                if (file.equals(candidate) || file.endsWith("/" + candidate)) {
                    return true;
                }
            }
        }
        return false;
    }
}
