package com.repomind.backend.testing.dto;

import java.util.List;

/**
 * Detected testing framework, language, and discovered test files for a repository.
 */
public record FrameworkDetectionResponse(
        String repositoryName,
        String repositoryUrl,
        String branch,
        String framework,
        String language,
        String projectDir,
        List<String> testFiles,
        boolean supported,
        String message
) {
}
