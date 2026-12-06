package com.repomind.backend.dto;

public record RepositoryTreeNodeDTO(
        String path,
        String name,
        String type,
        long size,
        String sha
) {
}
