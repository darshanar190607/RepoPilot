package com.repomind.backend.dto;

public record FrameworkResponse(
        String framework,
        String runtime,
        String startCommand,
        boolean supported,
        boolean previewEnabled
) {
}
