package com.repomind.backend.dto;

import java.util.List;

/**
 * Categorized technology stack identified in the analyzed repository.
 */
public record TechStackDTO(
        List<String> frontend,
        List<String> backend,
        List<String> database,
        List<String> cloud,
        List<String> devops,
        List<String> tools
) {
}
