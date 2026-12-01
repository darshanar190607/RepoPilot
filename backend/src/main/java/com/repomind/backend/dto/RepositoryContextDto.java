package com.repomind.backend.dto;

import java.util.List;
import java.util.Map;

/**
 * Structured repository context prepared within the configured file and token budget for AI analysis.
 */
public record RepositoryContextDto(
        String repositoryUrl,
        List<String> detectedTechnologies,
        Map<String, List<String>> environment,
        List<ExtractedFile> files,
        int totalFiles,
        int processedFiles,
        int estimatedTokens,
        String context
) {

    public record ExtractedFile(
            String path,
            String language,
            String content,
            int estimatedTokens
    ) {
    }
}
