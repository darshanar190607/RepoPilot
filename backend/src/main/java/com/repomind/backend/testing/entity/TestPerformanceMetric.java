package com.repomind.backend.testing.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * Persisted row in {@code app.test_performance_metrics}.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TestPerformanceMetric {
    private UUID id;
    private UUID runId;
    private long executionTimeMs;
    private double cpuPercent;
    private double memoryMb;
    private String slowTestsJson;
    private Long previousDurationMs;
    private Long deltaMs;
    private String trend;
}
