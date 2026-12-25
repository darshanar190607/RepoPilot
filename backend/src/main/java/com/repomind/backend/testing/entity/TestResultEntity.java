package com.repomind.backend.testing.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * Persisted row in {@code app.test_results}.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TestResultEntity {
    private UUID id;
    private UUID runId;
    private String testName;
    private String suiteName;
    private String status;
    private long durationMs;
    private String errorMessage;
}
