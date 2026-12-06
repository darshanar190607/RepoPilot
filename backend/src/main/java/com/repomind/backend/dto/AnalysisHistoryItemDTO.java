package com.repomind.backend.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Summary/detail DTO for persisted repository analysis records.
 */
public record AnalysisHistoryItemDTO(
        UUID id,
        String repoUrl,
        String repoName,
        String status,
        RepositoryAnalysisResult result,
        OffsetDateTime createdAt,
        String owner,
        String defaultBranch,
        String language,
        String commitSha
) {
}
