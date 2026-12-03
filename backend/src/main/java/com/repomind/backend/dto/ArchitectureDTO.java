package com.repomind.backend.dto;

import java.util.List;

/**
 * Architectural overview, key components, and data flow of the analyzed repository.
 */
public record ArchitectureDTO(
        String architectureType,
        String explanation,
        List<String> components,
        List<String> dataFlow
) {
}
