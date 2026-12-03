package com.repomind.backend.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Request payload for AI-powered repository analysis.
 */
public record RepositoryAnalysisRequest(
        @JsonAlias("repositoryUrl")
        @NotBlank(message = "Repository URL is required")
        @Pattern(
                regexp = "^https://(www\\.)?github\\.com/[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+(\\.git)?/?$",
                message = "Invalid GitHub repository URL"
        )
        String repoUrl
) {
}
