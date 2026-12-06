package com.repomind.backend.controller;

import tools.jackson.databind.ObjectMapper;
import com.repomind.backend.dto.AnalysisHistoryItemDTO;
import com.repomind.backend.dto.RepositoryAnalysisResult;
import com.repomind.backend.model.RepoAnalysis;
import com.repomind.backend.repository.RepoAnalysisRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * REST endpoints for listing, viewing, and deleting persisted repository analyses.
 */
@RestController
@RequestMapping("/api/v1/analysis")
@RequiredArgsConstructor
public class AnalysisHistoryController {

    private final RepoAnalysisRepository repoAnalysisRepository;
    private final ObjectMapper objectMapper;

    @GetMapping("/history")
    public ResponseEntity<List<AnalysisHistoryItemDTO>> getHistory() {
        List<AnalysisHistoryItemDTO> items = repoAnalysisRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::toDto)
                .toList();
        return ResponseEntity.ok(items);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AnalysisHistoryItemDTO> getAnalysisById(@PathVariable UUID id) {
        return repoAnalysisRepository.findById(id)
                .map(entity -> ResponseEntity.ok(toDto(entity)))
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAnalysis(@PathVariable UUID id) {
        if (!repoAnalysisRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repoAnalysisRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private AnalysisHistoryItemDTO toDto(RepoAnalysis entity) {
        RepositoryAnalysisResult parsedResult = null;
        if (entity.getResult() != null && !entity.getResult().isBlank()) {
            try {
                parsedResult = objectMapper.readValue(entity.getResult(), RepositoryAnalysisResult.class);
            } catch (Exception ignored) {
                // Return null parsedResult if legacy JSON cannot be deserialized
            }
        }
        var repo = entity.getRepository();
        return new AnalysisHistoryItemDTO(
                entity.getId(),
                entity.getRepoUrl() != null ? entity.getRepoUrl() : (repo != null ? repo.getRepoUrl() : null),
                entity.getRepoName() != null ? entity.getRepoName() : (repo != null ? repo.getRepoName() : null),
                entity.getStatus(),
                parsedResult,
                entity.getCreatedAt(),
                repo != null ? repo.getOwner() : null,
                repo != null ? repo.getDefaultBranch() : null,
                repo != null ? repo.getLanguage() : null,
                entity.getCommitSha()
        );
    }
}
