package com.repomind.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Request payload for ingesting a GitHub repository.
 */
public record RepositoryRequest(
        @NotBlank(message = "Repository URL is required")
        @Pattern(
                regexp = "^https?://(www\\.)?github\\.com/[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+(\\.git)?/?$",
                message = "Must be a valid GitHub repository URL (e.g., https://github.com/owner/repo)"
        )
        String url,

        String branch
) {
}
