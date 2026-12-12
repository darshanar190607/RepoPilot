package com.repomind.backend.controller;

import com.repomind.backend.dto.PreviewStartRequest;
import com.repomind.backend.dto.PreviewStatusResponse;
import com.repomind.backend.service.DockerPreviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * REST endpoints for managing isolated Docker-based repository live previews.
 */
@RestController
@RequestMapping("/api/v1/preview")
@RequiredArgsConstructor
public class PreviewController {

    private final DockerPreviewService dockerPreviewService;

    @PostMapping("/start")
    public ResponseEntity<PreviewStatusResponse> startPreview(@Valid @RequestBody PreviewStartRequest request) {
        return ResponseEntity.ok(dockerPreviewService.startPreview(request.repoUrl()));
    }

    @GetMapping("/{id}/status")
    public ResponseEntity<PreviewStatusResponse> getStatus(@PathVariable String id) {
        return ResponseEntity.ok(dockerPreviewService.getStatus(id));
    }

    @PostMapping("/{id}/stop")
    public ResponseEntity<PreviewStatusResponse> stopPreview(@PathVariable String id) {
        return ResponseEntity.ok(dockerPreviewService.stopPreview(id));
    }

    @GetMapping("/{id}/logs")
    public ResponseEntity<Map<String, Object>> getLogs(@PathVariable String id) {
        return ResponseEntity.ok(Map.of(
                "previewId", id,
                "logs", dockerPreviewService.getLogs(id)
        ));
    }

    @GetMapping("/history")
    public ResponseEntity<List<Map<String, Object>>> getHistory() {
        return ResponseEntity.ok(dockerPreviewService.getExecutionHistory());
    }
}
