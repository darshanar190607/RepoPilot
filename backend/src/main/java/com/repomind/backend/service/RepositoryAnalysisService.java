package com.repomind.backend.service;

import com.repomind.backend.dto.RepositoryAnalysisResult;
import com.repomind.backend.dto.RepositoryContextDto;
import com.repomind.backend.model.RepoAnalysis;
import com.repomind.backend.repository.RepoAnalysisRepository;
import com.repomind.backend.service.GitHubClientService.GitHubTreeResult;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.OffsetDateTime;
import java.util.Locale;
import java.util.Optional;

/**
 * Coordinates repository analysis with Supabase PostgreSQL caching, GitHub extraction,
 * token-budgeted context assembly, and Cloudflare AI inference.
 */
@Service
@RequiredArgsConstructor
public class RepositoryAnalysisService {

    private final GitHubClientService gitHubClientService;
    private final ContextPreparationService contextPreparationService;
    private final RepositoryContextBuilder contextBuilder;
    private final RepositoryAnalysisAIService aiService;
    private final RepoAnalysisRepository repository;
    private final ObjectMapper objectMapper;

    public RepositoryAnalysisResult analyze(String rawRepoUrl) {
        String normalizedUrl = normalizeRepoUrl(rawRepoUrl);

        // 1. Check cache
        Optional<RepoAnalysis> existing = repository.findFirstByRepoUrlOrderByCreatedAtDesc(normalizedUrl);
        if (existing.isPresent()
                && "COMPLETED".equals(existing.get().getStatus())
                && existing.get().getResult() != null) {
            return objectMapper.readValue(existing.get().getResult(), RepositoryAnalysisResult.class);
        }

        // 2. Fetch tree and extract budgeted files
        GitHubTreeResult treeResult = gitHubClientService.fetchRepositoryTree(normalizedUrl, null);
        RepositoryContextDto prepared = contextPreparationService.prepareContext(
                treeResult.owner(),
                treeResult.repository(),
                normalizedUrl,
                treeResult.files()
        );

        // 3. Build AI context
        String context = contextBuilder.buildContext(prepared.files());

        // 4. Generate AI analysis (outside any DB transaction)
        RepositoryAnalysisResult analysis = aiService.analyze(context);

        // 5. Save analysis
        RepoAnalysis entity = new RepoAnalysis();
        entity.setRepoUrl(normalizedUrl);
        entity.setRepoName(treeResult.repository());
        entity.setStatus("COMPLETED");
        entity.setResult(objectMapper.writeValueAsString(analysis));
        entity.setCreatedAt(OffsetDateTime.now());

        try {
            repository.save(entity);
        } catch (DataIntegrityViolationException ex) {
            // Another concurrent request already persisted this normalized URL; return the generated analysis.
        }

        // 6. Return result
        return analysis;
    }

    String normalizeRepoUrl(String rawUrl) {
        String cleaned = rawUrl.trim().replaceAll("/+$", "");
        if (cleaned.endsWith(".git")) {
            cleaned = cleaned.substring(0, cleaned.length() - 4);
        }
        return cleaned.toLowerCase(Locale.ROOT).replace("https://www.github.com/", "https://github.com/");
    }
}
