package com.repomind.backend.dto;

import java.util.List;

/**
 * Response payload containing the repository name and extracted text contents of filtered files.
 */
public record RepositoryContentResponse(
        String repository,
        List<ExtractedFileDto> files
) {
}
