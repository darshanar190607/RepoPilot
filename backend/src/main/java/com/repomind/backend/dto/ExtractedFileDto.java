package com.repomind.backend.dto;

/**
 * Represents a single extracted source file with its repository-relative path and decoded text content.
 */
public record ExtractedFileDto(
        String path,
        String content
) {
}
