package com.repomind.backend.controller;

import com.repomind.backend.dto.FrameworkResponse;
import com.repomind.backend.dto.RepositoryFileResponse;
import com.repomind.backend.dto.RepositoryTreeNodeDTO;
import com.repomind.backend.service.FrameworkDetectorService;
import com.repomind.backend.service.RepositoryExplorerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * REST endpoints for exploring repository file trees, file contents, and detected frameworks.
 */
@RestController
@RequestMapping("/api/repositories/{owner}/{repo}")
@RequiredArgsConstructor
public class RepositoryExplorerController {

    private final RepositoryExplorerService explorerService;
    private final FrameworkDetectorService frameworkDetectorService;

    @GetMapping("/tree")
    public ResponseEntity<Map<String, List<RepositoryTreeNodeDTO>>> getTree(
            @PathVariable String owner,
            @PathVariable String repo,
            @RequestParam(required = false) String branch
    ) {
        List<RepositoryTreeNodeDTO> files = explorerService.getRepositoryTree(owner, repo, branch);
        return ResponseEntity.ok(Map.of("files", files));
    }

    @GetMapping("/file")
    public ResponseEntity<RepositoryFileResponse> getFile(
            @PathVariable String owner,
            @PathVariable String repo,
            @RequestParam String path,
            @RequestParam(required = false) String branch
    ) {
        return ResponseEntity.ok(explorerService.getFileContent(owner, repo, path, branch));
    }

    @GetMapping("/framework")
    public ResponseEntity<FrameworkResponse> getFramework(
            @PathVariable String owner,
            @PathVariable String repo,
            @RequestParam(required = false) String branch
    ) {
        List<String> filePaths = explorerService.getRepositoryTree(owner, repo, branch).stream()
                .map(RepositoryTreeNodeDTO::path)
                .toList();
        return ResponseEntity.ok(frameworkDetectorService.detect(filePaths));
    }
}
