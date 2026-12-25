package com.repomind.backend.testing.dto;

/**
 * Individual test case execution result.
 */
public record TestCaseResultDTO(
        String testName,
        String suiteName,
        String status,
        long durationMs,
        String errorMessage
) {
}
