package com.repomind.backend.dto;

public record RepositoryFileResponse(
        String path,
        String name,
        String content,
        String encoding,
        long size
) {
}
