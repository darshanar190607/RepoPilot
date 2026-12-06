package com.repomind.backend.service;

import com.repomind.backend.dto.ArchitectureDTO;
import com.repomind.backend.dto.RepositoryAnalysisResult;
import com.repomind.backend.dto.RepositoryContextDto;
import com.repomind.backend.dto.RepositoryFileDto;
import com.repomind.backend.dto.TechStackDTO;
import com.repomind.backend.model.RepoAnalysis;
import com.repomind.backend.model.RepositoryEntity;
import com.repomind.backend.repository.RepoAnalysisRepository;
import com.repomind.backend.repository.RepositoryEntityRepository;
import com.repomind.backend.service.GitHubClientService.GitHubTreeResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RepositoryAnalysisServiceTest {

    @Mock
    private GitHubClientService gitHubClientService;

    @Mock
    private ContextPreparationService contextPreparationService;

    @Mock
    private RepositoryAnalysisAIService aiService;

    @Mock
    private RepoAnalysisRepository repository;

    @Mock
    private RepositoryEntityRepository repositoryEntityRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void returnsCachedAnalysisWithoutCallingGitHubOrAi() {
        RepositoryAnalysisService service = new RepositoryAnalysisService(
                gitHubClientService,
                contextPreparationService,
                new RepositoryContextBuilder(),
                aiService,
                repository,
                repositoryEntityRepository,
                objectMapper
        );

        RepositoryAnalysisResult cachedResult = sampleResult();
        RepoAnalysis entity = new RepoAnalysis();
        entity.setRepoUrl("https://github.com/spring-projects/spring-petclinic");
        entity.setStatus("COMPLETED");
        entity.setResult(objectMapper.writeValueAsString(cachedResult));

        when(repository.findFirstByRepoUrlOrderByCreatedAtDesc("https://github.com/spring-projects/spring-petclinic"))
                .thenReturn(Optional.of(entity));

        RepositoryAnalysisResult actual = service.analyze("https://github.com/Spring-Projects/spring-petclinic.git/");

        assertEquals(cachedResult.projectOverview(), actual.projectOverview());
        verifyNoInteractions(gitHubClientService, contextPreparationService, aiService);
    }

    @Test
    void extractsContextCallsAiAndPersistsResultOnCacheMiss() {
        RepositoryAnalysisService service = new RepositoryAnalysisService(
                gitHubClientService,
                contextPreparationService,
                new RepositoryContextBuilder(),
                aiService,
                repository,
                repositoryEntityRepository,
                objectMapper
        );

        String normalizedUrl = "https://github.com/spring-projects/spring-petclinic";
        when(repository.findFirstByRepoUrlOrderByCreatedAtDesc(normalizedUrl)).thenReturn(Optional.empty());
        when(repositoryEntityRepository.findByRepoUrl(normalizedUrl)).thenReturn(Optional.empty());
        when(repositoryEntityRepository.save(any(RepositoryEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        List<RepositoryFileDto> treeFiles = List.of(
                new RepositoryFileDto("pom.xml", "blob", 100, "sha1", "u1")
        );
        when(gitHubClientService.fetchRepositoryTree(normalizedUrl, null))
                .thenReturn(new GitHubTreeResult("spring-projects", "spring-petclinic", "main", false, treeFiles));

        RepositoryContextDto prepared = new RepositoryContextDto(
                normalizedUrl,
                List.of("Java"),
                Map.of("Java", List.of("pom.xml")),
                List.of(new RepositoryContextDto.ExtractedFile("pom.xml", "XML", "<project/>", 3)),
                1,
                1,
                3,
                "FILE: pom.xml\n<project/>"
        );
        when(contextPreparationService.prepareContext(
                eq("spring-projects"),
                eq("spring-petclinic"),
                eq(normalizedUrl),
                anyList()
        )).thenReturn(prepared);

        RepositoryAnalysisResult generated = sampleResult();
        when(aiService.analyze(any(String.class))).thenReturn(generated);

        RepositoryAnalysisResult actual = service.analyze(normalizedUrl);

        assertEquals("A sample Spring Boot application", actual.projectOverview());
        ArgumentCaptor<RepoAnalysis> captor = ArgumentCaptor.forClass(RepoAnalysis.class);
        verify(repository).save(captor.capture());
        assertEquals(normalizedUrl, captor.getValue().getRepoUrl());
        assertEquals("spring-petclinic", captor.getValue().getRepoName());
        assertEquals("COMPLETED", captor.getValue().getStatus());
    }

    private RepositoryAnalysisResult sampleResult() {
        return new RepositoryAnalysisResult(
                "A sample Spring Boot application",
                "Veterinary clinic management",
                List.of("Pet management"),
                new TechStackDTO(List.of(), List.of("Java", "Spring Boot"), List.of("H2"), List.of(), List.of(), List.of("Maven")),
                new ArchitectureDTO("Layered architecture", "Separates web, service, and repository layers.", List.of("Controller"), List.of("Client -> Controller")),
                List.of(),
                List.of("pom.xml"),
                List.of(),
                List.of(),
                "flowchart TD; A-->B;"
        );
    }
}
