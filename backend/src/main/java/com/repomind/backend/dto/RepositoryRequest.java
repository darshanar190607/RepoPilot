package com.repomind.backend.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Request payload for ingesting or preparing context for a GitHub repository.
 * Accepts both {@code repoUrl} and {@code repositoryUrl}.
 */
public record RepositoryRequest(
        @JsonAlias("repositoryUrl")
        @NotBlank(message = "Repository URL is required")
        @Pattern(
                regexp = "^https?://(www\\.)?github\\.com/[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+(\\.git)?/?$",
                message = "Must be a valid GitHub repository URL (e.g., https://github.com/owner/repo)"
        )
        String repoUrl,

        String branch
) {
}
