package com.repomind.backend.controller;

import com.repomind.backend.dto.RepositoryContextDto;
import com.repomind.backend.dto.RepositoryFileDto;
import com.repomind.backend.dto.RepositoryRequest;
import com.repomind.backend.dto.RepositoryTreeResponse;
import com.repomind.backend.exception.GitHubApiException;
import com.repomind.backend.service.ContextPreparationService;
import com.repomind.backend.service.GitHubClientService;
import com.repomind.backend.service.GitHubClientService.GitHubTreeResult;
import com.repomind.backend.service.RepositoryIngestionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RepositoryController.class)
class RepositoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RepositoryIngestionService repositoryIngestionService;

    @MockitoBean
    private GitHubClientService gitHubClientService;

    @MockitoBean
    private ContextPreparationService contextPreparationService;

    @Test
    void ingestEndpointReturnsRepositorySummary() throws Exception {
        RepositoryTreeResponse response = new RepositoryTreeResponse(
                "spring-projects",
                "spring-petclinic",
                "main",
                250,
                45,
                List.of("README.md", "pom.xml"),
                "SUCCESS"
        );
        when(repositoryIngestionService.ingestRepository(any(RepositoryRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/repository/ingest")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "repoUrl": "https://github.com/spring-projects/spring-petclinic"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.owner").value("spring-projects"))
                .andExpect(jsonPath("$.repository").value("spring-petclinic"))
                .andExpect(jsonPath("$.defaultBranch").value("main"))
                .andExpect(jsonPath("$.totalFiles").value(250))
                .andExpect(jsonPath("$.filteredFiles").value(45))
                .andExpect(jsonPath("$.selectedFiles[0]").value("README.md"))
                .andExpect(jsonPath("$.selectedFiles[1]").value("pom.xml"))
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }

    @Test
    void contextEndpointAcceptsRepositoryUrlAliasAndReturnsContext() throws Exception {
        List<RepositoryFileDto> files = List.of(
                new RepositoryFileDto("pom.xml", "blob", 120, "sha1", "u1")
        );
        when(gitHubClientService.fetchRepositoryTree("https://github.com/example/spring-project", null))
                .thenReturn(new GitHubTreeResult("example", "spring-project", "main", false, files));

        RepositoryContextDto contextDto = new RepositoryContextDto(
                "https://github.com/example/spring-project",
                List.of("Java"),
                Map.of("Java", List.of("pom.xml")),
                List.of(new RepositoryContextDto.ExtractedFile("pom.xml", "XML", "<project/>", 3)),
                1,
                1,
                3,
                "\n\nFILE: pom.xml\n<project/>"
        );
        when(contextPreparationService.prepareContext(
                eq("example"),
                eq("spring-project"),
                eq("https://github.com/example/spring-project"),
                anyList()
        )).thenReturn(contextDto);

        mockMvc.perform(post("/api/v1/repository/context")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "repositoryUrl": "https://github.com/example/spring-project"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.repositoryUrl").value("https://github.com/example/spring-project"))
                .andExpect(jsonPath("$.detectedTechnologies[0]").value("Java"))
                .andExpect(jsonPath("$.processedFiles").value(1))
                .andExpect(jsonPath("$.estimatedTokens").value(3));
    }

    @Test
    void ingestEndpointRejectsInvalidUrl() throws Exception {
        mockMvc.perform(post("/api/v1/repository/ingest")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "repoUrl": "https://example.com/not-github"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.repoUrl").exists());
    }

    @Test
    void ingestEndpointPropagatesGitHubNotFoundError() throws Exception {
        when(repositoryIngestionService.ingestRepository(any(RepositoryRequest.class)))
                .thenThrow(new GitHubApiException(HttpStatus.NOT_FOUND, "GitHub resource not found: repository octocat/missing"));

        mockMvc.perform(post("/api/v1/repository/ingest")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "repoUrl": "https://github.com/octocat/missing"
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("GitHub resource not found: repository octocat/missing"));
    }
}
