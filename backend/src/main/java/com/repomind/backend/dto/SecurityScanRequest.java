package com.repomind.backend.dto;

import org.springframework.util.StringUtils;

/**
 * Request payload to start a static security scan for a GitHub repository.
 * Supports either a full {@code repoUrl} or {@code owner}/{@code repo} coordinates.
 */
public record SecurityScanRequest(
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
