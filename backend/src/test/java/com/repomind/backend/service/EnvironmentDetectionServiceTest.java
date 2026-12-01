package com.repomind.backend.service;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class EnvironmentDetectionServiceTest {

    private final EnvironmentDetectionService service = new EnvironmentDetectionService();

    @Test
    void detectsTechnologiesFromMarkerFiles() {
        Map<String, List<String>> detected = service.detect(List.of(
                "pom.xml",
                "Dockerfile",
                "README.md",
                "src/main/java/App.java"
        ));

        assertEquals(List.of("pom.xml"), detected.get("Java"));
        assertEquals(List.of("dockerfile"), detected.get("Docker"));
        assertFalse(detected.containsKey("Python"));
    }
}
