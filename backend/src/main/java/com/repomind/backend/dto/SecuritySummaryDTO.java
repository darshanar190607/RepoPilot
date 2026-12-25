package com.repomind.backend.dto;

/**
 * Severity breakdown counts for a security scan.
 */
public record SecuritySummaryDTO(
        int critical,
        int high,
        int medium,
        int low
) {
}
