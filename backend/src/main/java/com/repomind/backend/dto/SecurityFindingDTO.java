package com.repomind.backend.dto;

/**
 * Normalized security finding returned by the dependency, secret, or config scanners.
 * Any secret evidence is masked before creating this DTO.
 */
public record SecurityFindingDTO(
        String id,
        String category,
        String severity,
        String title,
        String filePath,
        Integer lineNumber,
        String description,
        String recommendation,
        String advisoryId
) {
}
