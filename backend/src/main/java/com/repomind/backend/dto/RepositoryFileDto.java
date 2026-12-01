package com.repomind.backend.dto;

/**
 * Represents a single file entry from a GitHub repository tree.
 */
public record RepositoryFileDto(
        String path,
        String type,
        long size,
        String sha,
        String url
) {
}
