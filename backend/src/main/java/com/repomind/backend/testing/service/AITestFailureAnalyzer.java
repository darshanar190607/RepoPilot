package com.repomind.backend.testing.service;

import com.repomind.backend.testing.dto.AIFailureExplanationDTO;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

/**
 * Reuses Spring AI {@link ChatClient} to explain failed test runs,
 * pinpoint suspected files, identify root causes, and suggest fixes.
 */
@Service
@RequiredArgsConstructor
public class AITestFailureAnalyzer {

    private static final Logger log = LoggerFactory.getLogger(AITestFailureAnalyzer.class);
    private static final int MAX_LOG_CHARS = 6000;

    private final ChatClient chatClient;
    private final ObjectMapper objectMapper;

    public AIFailureExplanationDTO explainFailure(String repositoryName, String framework, String logs) {
        String truncatedLogs = logs != null && logs.length() > MAX_LOG_CHARS
                ? logs.substring(logs.length() - MAX_LOG_CHARS)
                : (logs == null ? "" : logs);

        String prompt = """
                You are RepoMind, a senior software engineer diagnosing a failed %s test run for repository %s.
                Analyze these test execution logs and return ONLY a valid JSON object (no markdown fences) with this schema:
                {
                  "summary": "short 1-2 sentence explanation of why the tests failed",
                  "suspectedFile": "path/to/file or unknown",
                  "rootCause": "concise technical root cause",
                  "suggestedFix": "concrete code or config fix",
                  "nextSteps": ["step 1", "step 2"]
                }

                Logs:
                %s
                """.formatted(framework, repositoryName, truncatedLogs);

        try {
            String raw = chatClient.prompt()
                    .user(prompt)
                    .call()
                    .content();
            String cleaned = stripCodeFences(raw);
            return objectMapper.readValue(cleaned, AIFailureExplanationDTO.class);
        } catch (Exception ex) {
            log.warn("AI test failure explanation fallback triggered: {}", ex.getMessage());
            return new AIFailureExplanationDTO(
                    "Automated test execution failed for " + repositoryName + " (" + framework + ").",
                    "See execution logs",
                    "Test runner exited with a non-zero status. Review the stack trace or assertion errors in the logs.",
                    "Inspect the failing test case assertions, missing environment variables, or dependency setup.",
                    List.of("Open the Execution Logs tab to inspect the exact failure line.", "Re-run tests locally or fix the failing assertion.")
            );
        }
    }

    private String stripCodeFences(String raw) {
        if (raw == null) {
            return "{}";
        }
        String trimmed = raw.trim();
        if (trimmed.startsWith("```")) {
            int firstNewline = trimmed.indexOf('\n');
            if (firstNewline > 0) {
                trimmed = trimmed.substring(firstNewline + 1);
            }
            if (trimmed.endsWith("```")) {
                trimmed = trimmed.substring(0, trimmed.length() - 3);
            }
        }
        return trimmed.trim();
    }
}
