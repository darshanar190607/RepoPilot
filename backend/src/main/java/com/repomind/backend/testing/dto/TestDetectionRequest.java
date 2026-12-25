package com.repomind.backend.testing.dto;

import org.springframework.util.StringUtils;

/**
 * Request payload to detect frameworks or execute tests for a GitHub repository.
 */
public record TestDetectionRequest(
        String repoUrl,
        String owner,
        String repo,
        String branch
) {
    public String resolveRepoUrl() {
        if (StringUtils.hasText(repoUrl)) {
            return repoUrl.trim();
        }
        if (StringUtils.hasText(owner) && StringUtils.hasText(repo)) {
            return "https://github.com/" + owner.trim() + "/" + repo.trim();
        }
        throw new IllegalArgumentException("Either 'repoUrl' or both 'owner' and 'repo' must be provided.");
    }
}
