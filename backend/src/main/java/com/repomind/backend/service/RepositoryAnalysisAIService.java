package com.repomind.backend.service;

import com.repomind.backend.dto.RepositoryAnalysisResult;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

/**
 * Sends repository context to the configured LLM via Spring AI and parses the structured JSON response.
 */
@Service
@RequiredArgsConstructor
public class RepositoryAnalysisAIService {

    private static final Logger log = LoggerFactory.getLogger(RepositoryAnalysisAIService.class);

    private final ChatClient chatClient;
    private final ObjectMapper objectMapper;

    public RepositoryAnalysisResult analyze(String repositoryContext) {
        String systemPrompt = """
                You are RepoMind, a senior software architect and technical interviewer.

                Analyze the supplied GitHub repository.

                Rules:
                1. Use only evidence from the supplied files.
                2. Never invent API endpoints or technologies.
                3. Mark unavailable information as unknown.
                4. Explain the architecture clearly.
                5. Generate useful technical interview questions.
                6. Generate HR interview questions.
                7. Generate a valid Mermaid architecture diagram as a single JSON string (use \\n for line breaks).
                8. Return ONLY a single valid JSON object. No markdown, no code fences, no commentary.
                """;

        String userPrompt = """
                Analyze this repository:

                %s

                Return ONLY a valid JSON object matching this exact schema (no markdown code fences, no extra text):
                {
                  "projectOverview": "string",
                  "problemStatement": "string",
                  "keyFeatures": ["string"],
                  "techStack": {
                    "frontend": ["string"],
                    "backend": ["string"],
                    "database": ["string"],
                    "cloud": ["string"],
                    "devops": ["string"],
                    "tools": ["string"]
                  },
                  "architecture": {
                    "architectureType": "string",
                    "explanation": "string",
                    "components": ["string"],
                    "dataFlow": ["string"]
                  },
                  "apiEndpoints": [
                    {
                      "method": "GET",
                      "endpoint": "/example",
                      "purpose": "string",
                      "sourceFile": "string"
                    }
                  ],
                  "importantFiles": ["string"],
                  "technicalQuestions": [
                    {
                      "question": "string",
                      "answer": "string",
                      "difficulty": "Easy|Medium|Hard"
                    }
                  ],
                  "hrQuestions": [
                    {
                      "question": "string",
                      "answer": "string",
                      "difficulty": "Easy|Medium|Hard"
                    }
                  ],
                  "mermaidDiagram": "flowchart TD\\n  A[Client] --> B[Server]"
                }
                """.formatted(repositoryContext);

        String response = chatClient.prompt()
                .system(systemPrompt)
                .user(userPrompt)
                .call()
                .content();

        if (response == null || response.isBlank()) {
            throw new IllegalStateException("AI returned an empty analysis response");
        }

        String cleanedJson = extractJsonObject(response);

        try {
            return objectMapper.readValue(cleanedJson, RepositoryAnalysisResult.class);
        } catch (JacksonException exception) {
            log.error("Failed to parse AI analysis JSON. Error: {}. Raw response: {}",
                    exception.getMessage(), response);
            throw new IllegalStateException("AI returned an invalid analysis response", exception);
        }
    }

    private String extractJsonObject(String raw) {
        String trimmed = raw.trim();
        if (trimmed.startsWith("```")) {
            int firstNewline = trimmed.indexOf('\n');
            if (firstNewline != -1) {
                trimmed = trimmed.substring(firstNewline + 1);
            }
            if (trimmed.endsWith("```")) {
                trimmed = trimmed.substring(0, trimmed.length() - 3);
            }
            trimmed = trimmed.trim();
        }

        int firstBrace = trimmed.indexOf('{');
        int lastBrace = trimmed.lastIndexOf('}');
        if (firstBrace != -1 && lastBrace > firstBrace) {
            return trimmed.substring(firstBrace, lastBrace + 1);
        }
        return trimmed;
    }
}
