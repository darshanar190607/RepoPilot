package com.repomind.backend.dto;

import java.util.List;

/**
 * Response payload containing the filtered repository file tree and summary counts.
 */
public record RepositoryTreeResponse(
        String owner,
        String repository,
        String branch,
        int totalFiles,
        int filteredFiles,
        boolean truncated,
        List<RepositoryFileDto> files
) {
}
