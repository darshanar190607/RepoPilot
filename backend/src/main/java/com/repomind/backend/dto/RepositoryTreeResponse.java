package com.repomind.backend.dto;

import java.util.List;

/**
 * Response payload summarizing the ingested repository and selected file paths.
 */
public record RepositoryTreeResponse(
        String owner,
        String repository,
        String defaultBranch,
        int totalFiles,
        int filteredFiles,
        List<String> selectedFiles,
        String status
) {
}
