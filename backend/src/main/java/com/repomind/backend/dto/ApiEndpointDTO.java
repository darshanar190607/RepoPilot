package com.repomind.backend.dto;

/**
 * Represents a REST or HTTP endpoint discovered in the repository source code.
 */
public record ApiEndpointDTO(
        String method,
        String endpoint,
        String purpose,
        String sourceFile
) {
}
