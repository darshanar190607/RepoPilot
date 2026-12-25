package com.repomind.backend.dto;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Complete security scan summary and findings payload.
 */
public record SecurityScanResponse(
        String scanId,
        String repositoryName,
        String repositoryUrl,
        String branch,
        String status,
        int riskScore,
        SecuritySummaryDTO summary,
        int totalFindings,
        OffsetDateTime createdAt,
        List<SecurityFindingDTO> findings,
        List<DependencyFindingDTO> dependencies
) {
}
