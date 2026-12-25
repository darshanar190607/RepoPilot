package com.repomind.backend.testing.dto;

import java.util.List;

/**
 * Execution performance metrics and historical comparison for a test run.
 */
public record TestPerformanceDTO(
        long executionTimeMs,
        double cpuPercent,
        double memoryMb,
        List<String> slowTests,
        Long previousDurationMs,
        Long deltaMs,
        String trend
) {
}
