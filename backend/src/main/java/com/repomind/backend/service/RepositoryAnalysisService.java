package com.repomind.backend.service;

import com.repomind.backend.dto.RepositoryAnalysisResult;
import com.repomind.backend.dto.RepositoryContextDto;
import com.repomind.backend.model.RepoAnalysis;
import com.repomind.backend.model.RepositoryEntity;
import com.repomind.backend.repository.RepoAnalysisRepository;
import com.repomind.backend.repository.RepositoryEntityRepository;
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
    private final RepositoryEntityRepository repositoryEntityRepository;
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

        // 3. Upsert repository record in app.repositories
        String primaryLanguage = (prepared.detectedTechnologies() != null && !prepared.detectedTechnologies().isEmpty())
                ? prepared.detectedTechnologies().get(0)
                : null;
        RepositoryEntity repoEntity = findOrCreateRepository(
                normalizedUrl,
                treeResult.repository(),
                treeResult.owner(),
                treeResult.branch(),
                primaryLanguage
        );

        // 4. Build AI context and generate AI analysis (outside any DB transaction)
        String context = contextBuilder.buildContext(prepared.files());
        RepositoryAnalysisResult analysis;
        try {
            analysis = aiService.analyze(context);
        } catch (RuntimeException ex) {
            saveAnalysisRecord(repoEntity, normalizedUrl, treeResult.repository(), "FAILED", null);
            throw ex;
        }

        // 5. Save completed analysis
        saveAnalysisRecord(
                repoEntity,
                normalizedUrl,
                treeResult.repository(),
                "COMPLETED",
                objectMapper.writeValueAsString(analysis)
        );

        // 6. Return result
        return analysis;
    }

    private RepositoryEntity findOrCreateRepository(
            String normalizedUrl,
            String repoName,
            String owner,
            String defaultBranch,
            String language
    ) {
        return repositoryEntityRepository.findByRepoUrl(normalizedUrl)
                .map(existing -> {
                    boolean changed = false;
                    if (existing.getDefaultBranch() == null && defaultBranch != null) {
                        existing.setDefaultBranch(defaultBranch);
                        changed = true;
                    }
                    if (existing.getLanguage() == null && language != null) {
                        existing.setLanguage(language);
                        changed = true;
                    }
                    return changed ? repositoryEntityRepository.save(existing) : existing;
                })
                .orElseGet(() -> {
                    RepositoryEntity entity = new RepositoryEntity();
                    entity.setRepoUrl(normalizedUrl);
                    entity.setRepoName(repoName);
                    entity.setOwner(owner);
                    entity.setDefaultBranch(defaultBranch);
                    entity.setLanguage(language);
                    entity.setCreatedAt(OffsetDateTime.now());
                    try {
                        return repositoryEntityRepository.save(entity);
                    } catch (DataIntegrityViolationException ex) {
                        return repositoryEntityRepository.findByRepoUrl(normalizedUrl)
                                .orElseThrow(() -> ex);
                    }
                });
    }

    private void saveAnalysisRecord(
            RepositoryEntity repoEntity,
            String normalizedUrl,
            String repoName,
            String status,
            String resultJson
    ) {
        RepoAnalysis entity = new RepoAnalysis();
        entity.setRepository(repoEntity);
        entity.setRepoUrl(normalizedUrl);
        entity.setRepoName(repoName);
        entity.setStatus(status);
        entity.setResult(resultJson);
        entity.setCreatedAt(OffsetDateTime.now());
        repository.save(entity);
    }

    String normalizeRepoUrl(String rawUrl) {
        String cleaned = rawUrl.trim().replaceAll("/+$", "");
        if (cleaned.endsWith(".git")) {
            cleaned = cleaned.substring(0, cleaned.length() - 4);
        }
        return cleaned.toLowerCase(Locale.ROOT).replace("https://www.github.com/", "https://github.com/");
    }
}
