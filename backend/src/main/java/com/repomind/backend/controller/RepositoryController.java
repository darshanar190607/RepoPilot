package com.repomind.backend.controller;

import com.repomind.backend.dto.RepositoryRequest;
import com.repomind.backend.dto.RepositoryTreeResponse;
import com.repomind.backend.service.RepositoryIngestionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints for ingesting GitHub repositories.
 */
@RestController
@RequestMapping("/api/v1/repositories")
public class RepositoryController {

    private final RepositoryIngestionService repositoryIngestionService;

    public RepositoryController(RepositoryIngestionService repositoryIngestionService) {
        this.repositoryIngestionService = repositoryIngestionService;
    }

    @PostMapping("/ingest")
    public ResponseEntity<RepositoryTreeResponse> ingestRepository(@Valid @RequestBody RepositoryRequest request) {
        return ResponseEntity.ok(repositoryIngestionService.ingestRepository(request));
    }
}
