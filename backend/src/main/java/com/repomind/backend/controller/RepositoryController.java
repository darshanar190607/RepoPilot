package com.repomind.backend.controller;

import com.repomind.backend.dto.RepositoryContentResponse;
import com.repomind.backend.dto.RepositoryContextDto;
import com.repomind.backend.dto.RepositoryRequest;
import com.repomind.backend.dto.RepositoryTreeResponse;
import com.repomind.backend.service.ContextPreparationService;
import com.repomind.backend.service.GitHubClientService;
import com.repomind.backend.service.GitHubClientService.GitHubTreeResult;
import com.repomind.backend.service.RepositoryIngestionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints for ingesting GitHub repositories and preparing AI-ready context.
 */
@RestController
@RequestMapping("/api/v1/repository")
public class RepositoryController {

    private final RepositoryIngestionService repositoryIngestionService;
    private final GitHubClientService gitHubClientService;
    private final ContextPreparationService contextPreparationService;

    public RepositoryController(
            RepositoryIngestionService repositoryIngestionService,
            GitHubClientService gitHubClientService,
            ContextPreparationService contextPreparationService
    ) {
        this.repositoryIngestionService = repositoryIngestionService;
        this.gitHubClientService = gitHubClientService;
        this.contextPreparationService = contextPreparationService;
    }

    @PostMapping("/ingest")
    public ResponseEntity<RepositoryTreeResponse> ingestRepository(@Valid @RequestBody RepositoryRequest request) {
        return ResponseEntity.ok(repositoryIngestionService.ingestRepository(request));
    }

    @PostMapping("/extract")
    public ResponseEntity<RepositoryContentResponse> extractRepositoryContent(@Valid @RequestBody RepositoryRequest request) {
        return ResponseEntity.ok(repositoryIngestionService.extractRepositoryContent(request));
    }

    @PostMapping("/context")
    public ResponseEntity<RepositoryContextDto> prepareContext(@Valid @RequestBody RepositoryRequest request) {
        GitHubTreeResult treeResult = gitHubClientService.fetchRepositoryTree(request.repoUrl(), request.branch());
        RepositoryContextDto result = contextPreparationService.prepareContext(
                treeResult.owner(),
                treeResult.repository(),
                request.repoUrl(),
                treeResult.files()
        );
        return ResponseEntity.ok(result);
    }
}
