package com.repomind.backend.controller;

import com.repomind.backend.dto.ArchitectureDTO;
import com.repomind.backend.dto.RepositoryAnalysisResult;
import com.repomind.backend.dto.TechStackDTO;
import com.repomind.backend.service.RepositoryAnalysisService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RepositoryAnalysisController.class)
class RepositoryAnalysisControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RepositoryAnalysisService analysisService;

    @Test
    void analyzeEndpointReturnsStructuredAnalysis() throws Exception {
        RepositoryAnalysisResult result = new RepositoryAnalysisResult(
                "A sample Spring Boot application",
                "Veterinary clinic management",
                List.of("Pet management"),
                new TechStackDTO(List.of(), List.of("Java", "Spring Boot"), List.of("H2"), List.of(), List.of(), List.of("Maven")),
                new ArchitectureDTO("Layered architecture", "Clean layered design.", List.of("Controller"), List.of("HTTP -> Controller")),
                List.of(),
                List.of("pom.xml"),
                List.of(),
                List.of(),
                "flowchart TD; A-->B;"
        );
        when(analysisService.analyze("https://github.com/spring-projects/spring-petclinic"))
                .thenReturn(result);

        mockMvc.perform(post("/api/v1/repository/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "repoUrl": "https://github.com/spring-projects/spring-petclinic"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectOverview").value("A sample Spring Boot application"))
                .andExpect(jsonPath("$.techStack.backend[0]").value("Java"))
                .andExpect(jsonPath("$.mermaidDiagram").value("flowchart TD; A-->B;"));
    }

    @Test
    void analyzeEndpointRejectsNonGitHubUrl() throws Exception {
        mockMvc.perform(post("/api/v1/repository/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "repoUrl": "http://localhost:8080/internal"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.repoUrl").value("Invalid GitHub repository URL"));
    }
}
