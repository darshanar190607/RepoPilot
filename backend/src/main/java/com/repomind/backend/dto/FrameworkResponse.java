package com.repomind.backend.dto;

public record FrameworkResponse(
        String framework,
        String runtime,
        boolean supported,
        boolean previewEnabled
) {
}
