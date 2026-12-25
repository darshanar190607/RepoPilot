package com.repomind.backend.dto;

/**
 * Dependency vulnerability report row for a detected package (npm, Maven, or PyPI).
 */
public record DependencyFindingDTO(
        String packageName,
        String version,
        String ecosystem,
        String severity,
        String status,
        String advisoryId,
        String filePath,
        String recommendation
) {
}
