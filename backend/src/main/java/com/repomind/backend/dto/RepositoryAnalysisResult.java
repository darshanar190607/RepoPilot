package com.repomind.backend.dto;

import java.util.List;

/**
 * Structured AI analysis output for a GitHub repository.
 */
public record RepositoryAnalysisResult(
        String projectOverview,
        String problemStatement,
        List<String> keyFeatures,
        TechStackDTO techStack,
        ArchitectureDTO architecture,
        List<ApiEndpointDTO> apiEndpoints,
        List<String> importantFiles,
        List<InterviewQuestionDTO> technicalQuestions,
        List<InterviewQuestionDTO> hrQuestions,
        String mermaidDiagram
) {
}
