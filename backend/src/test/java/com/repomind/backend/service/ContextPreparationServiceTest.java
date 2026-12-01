package com.repomind.backend.service;

import com.repomind.backend.dto.RepositoryContextDto;
import com.repomind.backend.dto.RepositoryFileDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContextPreparationServiceTest {

    @Mock
    private CodeExtractionService extractionService;

    @Test
    void preparesTokenBudgetedContextWithDetectedEnvironmentAndLanguages() {
        ContextPreparationService service = new ContextPreparationService(
                new FileFilteringService(),
                extractionService,
                new EnvironmentDetectionService()
        );

        RepositoryFileDto pom = new RepositoryFileDto("pom.xml", "blob", 100, "sha1", "u1");
        RepositoryFileDto app = new RepositoryFileDto("src/main/java/App.java", "blob", 100, "sha2", "u2");
        RepositoryFileDto ignored = new RepositoryFileDto("node_modules/pkg/index.js", "blob", 100, "sha3", "u3");

        when(extractionService.extractCode(eq("example"), eq("spring-project"), eq(pom)))
                .thenReturn("<project></project>");
        when(extractionService.extractCode(eq("example"), eq("spring-project"), eq(app)))
                .thenReturn("public class App {}");

        RepositoryContextDto result = service.prepareContext(
                "example",
                "spring-project",
                "https://github.com/example/spring-project",
                List.of(pom, app, ignored)
        );

        assertEquals("https://github.com/example/spring-project", result.repositoryUrl());
        assertEquals(List.of("Java"), result.detectedTechnologies());
        assertEquals(List.of("pom.xml"), result.environment().get("Java"));
        assertEquals(3, result.totalFiles());
        assertEquals(2, result.processedFiles());
        assertEquals(2, result.files().size());
        assertEquals("XML", result.files().get(0).language());
        assertEquals("Java", result.files().get(1).language());
        assertTrue(result.estimatedTokens() > 0);
        assertTrue(result.context().contains("FILE: pom.xml"));
        assertTrue(result.context().contains("FILE: src/main/java/App.java"));
    }

    @Test
    void skipsFileWhenAddingItWouldExceedMaxTokenBudget() {
        ContextPreparationService service = new ContextPreparationService(
                new FileFilteringService(),
                extractionService,
                new EnvironmentDetectionService()
        );

        RepositoryFileDto small = new RepositoryFileDto("README.md", "blob", 100, "sha1", "u1");
        RepositoryFileDto huge = new RepositoryFileDto("src/Big.java", "blob", 60_000, "sha2", "u2");

        when(extractionService.extractCode(eq("example"), eq("repo"), eq(small)))
                .thenReturn("# Hello");
        when(extractionService.extractCode(eq("example"), eq("repo"), eq(huge)))
                .thenReturn("a".repeat(60_000)); // 15,000 tokens > 12,000 budget

        RepositoryContextDto result = service.prepareContext(
                "example",
                "repo",
                "https://github.com/example/repo",
                List.of(small, huge)
        );

        assertEquals(1, result.processedFiles());
        assertEquals("README.md", result.files().getFirst().path());
        assertTrue(result.estimatedTokens() <= ContextPreparationService.MAX_TOTAL_TOKENS);
    }
}
