package com.repomind.backend.dto;

/**
 * Response payload from the GitHub Git Blobs API.
 */
public record GitHubBlobResponse(
        String sha,
        String node_id,
        Integer size,
        String url,
        String content,
        String encoding
) {
}
