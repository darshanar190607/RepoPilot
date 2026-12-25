package com.repomind.backend.testing.dto;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Complete test execution run summary, case results, performance, and AI failure explanation.
 */
public record TestingRunResponse(
        String runId,
        String repositoryName,
        String repositoryUrl,
        String branch,
        String framework,
        String language,
        String status,
        int totalTests,
        int passedTests,
        int failedTests,
        int skippedTests,
        long durationMs,
        String logs,
        List<TestCaseResultDTO> results,
        TestPerformanceDTO performance,
        AIFailureExplanationDTO aiExplanation,
        OffsetDateTime createdAt
) {
}
