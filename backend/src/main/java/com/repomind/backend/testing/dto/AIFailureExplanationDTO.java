package com.repomind.backend.testing.dto;

import java.util.List;

/**
 * AI-generated root cause analysis and remediation for failed tests.
 */
public record AIFailureExplanationDTO(
        String summary,
        String suspectedFile,
        String rootCause,
        String suggestedFix,
        List<String> nextSteps
) {
}
