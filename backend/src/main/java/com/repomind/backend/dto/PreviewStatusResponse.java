package com.repomind.backend.dto;

public record PreviewStatusResponse(
        String previewId,
        String repoUrl,
        String previewUrl,
        String status,
        String framework,
        String message
) {
}
