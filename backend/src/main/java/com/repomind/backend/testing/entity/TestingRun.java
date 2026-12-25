package com.repomind.backend.testing.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Persisted row in {@code app.testing_runs}.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TestingRun {
    private UUID id;
    private String repositoryName;
    private String repositoryUrl;
    private String branch;
    private String framework;
    private String language;
    private String status;
    private int totalTests;
    private int passedTests;
    private int failedTests;
    private int skippedTests;
    private long durationMs;
    private String logs;
    private String aiExplanationJson;
    private OffsetDateTime createdAt;
}
