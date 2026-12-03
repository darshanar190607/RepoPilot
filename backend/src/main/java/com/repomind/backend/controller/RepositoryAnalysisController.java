package com.repomind.backend.controller;

import com.repomind.backend.dto.RepositoryAnalysisRequest;
import com.repomind.backend.dto.RepositoryAnalysisResult;
import com.repomind.backend.service.RepositoryAnalysisService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoint for AI-powered GitHub repository analysis.
 */
@RestController
@RequestMapping("/api/v1/repository")
@RequiredArgsConstructor
public class RepositoryAnalysisController {

    private final RepositoryAnalysisService analysisService;

    @PostMapping("/analyze")
    public ResponseEntity<RepositoryAnalysisResult> analyze(
            @Valid @RequestBody RepositoryAnalysisRequest request
    ) {
        RepositoryAnalysisResult result = analysisService.analyze(request.repoUrl());
        return ResponseEntity.ok(result);
    }
}
