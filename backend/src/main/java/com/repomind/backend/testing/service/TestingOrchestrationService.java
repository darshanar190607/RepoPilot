package com.repomind.backend.testing.service;

import com.repomind.backend.testing.dto.AIFailureExplanationDTO;
import com.repomind.backend.testing.dto.FrameworkDetectionResponse;
import com.repomind.backend.testing.dto.TestCaseResultDTO;
import com.repomind.backend.testing.dto.TestDetectionRequest;
import com.repomind.backend.testing.dto.TestPerformanceDTO;
import com.repomind.backend.testing.dto.TestingRunResponse;
import com.repomind.backend.testing.entity.TestPerformanceMetric;
import com.repomind.backend.testing.entity.TestResultEntity;
import com.repomind.backend.testing.entity.TestingRun;
import com.repomind.backend.testing.repository.TestingRunRepository;
import com.repomind.backend.testing.service.DockerTestExecutionService.DockerTestOutcome;
import com.repomind.backend.testing.service.TestResultParser.ParsedTestSummary;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Coordinates framework detection, isolated Docker test execution, result parsing,
 * performance comparison, AI failure analysis, and Supabase persistence.
 */
@Service
@RequiredArgsConstructor
public class TestingOrchestrationService {

    private final TestFrameworkDetector frameworkDetector;
    private final DockerTestExecutionService dockerTestExecutionService;
    private final TestResultParser testResultParser;
    private final TestPerformanceAnalyzer performanceAnalyzer;
    private final AITestFailureAnalyzer aiFailureAnalyzer;
    private final TestingRunRepository testingRunRepository;
    private final ObjectMapper objectMapper;

    public List<String> getSupportedFrameworks() {
        return frameworkDetector.getSupportedFrameworks();
    }

    public FrameworkDetectionResponse detectFramework(TestDetectionRequest request) {
        return frameworkDetector.detect(request.resolveRepoUrl(), request.branch());
    }

    public TestingRunResponse runTests(TestDetectionRequest request) {
        String repoUrl = request.resolveRepoUrl();
        FrameworkDetectionResponse detected = frameworkDetector.detect(repoUrl, request.branch());

        UUID runId = UUID.randomUUID();
        OffsetDateTime now = OffsetDateTime.now();

        if (!detected.supported()) {
            TestingRun unsupportedRun = new TestingRun(
                    runId, detected.repositoryName(), repoUrl, detected.branch(),
                    detected.framework(), detected.language(), "UNSUPPORTED",
                    0, 0, 0, 0, 0, detected.message(), null, now
            );
            testingRunRepository.saveRun(unsupportedRun);
            return new TestingRunResponse(
                    runId.toString(), detected.repositoryName(), repoUrl, detected.branch(),
                    detected.framework(), detected.language(), "UNSUPPORTED",
                    0, 0, 0, 0, 0, detected.message(), List.of(),
                    new TestPerformanceDTO(0, 0, 0, List.of(), null, null, "BASELINE"),
                    null, now
            );
        }

        DockerTestOutcome outcome = dockerTestExecutionService.executeTests(
                repoUrl, detected.branch(), detected.framework(), detected.projectDir()
        );

        ParsedTestSummary parsed = testResultParser.parse(
                detected.framework(), outcome.logs(), outcome.exitCode()
        );

        String status = (!outcome.dockerAvailable() || outcome.exitCode() != 0 || parsed.failedTests() > 0)
                ? "FAILED"
                : "PASSED";

        Optional<TestingRun> previousRun = testingRunRepository.findPreviousRunForRepo(repoUrl, runId);
        TestPerformanceDTO performance = performanceAnalyzer.analyze(
                outcome.durationMs(),
                outcome.cpuPercent(),
                outcome.memoryMb(),
                parsed.cases(),
                previousRun
        );

        AIFailureExplanationDTO aiExplanation = "FAILED".equals(status) && outcome.dockerAvailable()
                ? aiFailureAnalyzer.explainFailure(detected.repositoryName(), detected.framework(), outcome.logs())
                : null;

        TestingRun runEntity = new TestingRun(
                runId,
                detected.repositoryName(),
                repoUrl,
                detected.branch(),
                detected.framework(),
                detected.language(),
                status,
                parsed.totalTests(),
                parsed.passedTests(),
                parsed.failedTests(),
                parsed.skippedTests(),
                outcome.durationMs(),
                outcome.logs(),
                serializeSafe(aiExplanation),
                now
        );
        testingRunRepository.saveRun(runEntity);

        List<TestResultEntity> resultEntities = parsed.cases().stream()
                .map(c -> new TestResultEntity(
                        UUID.randomUUID(), runId, c.testName(), c.suiteName(),
                        c.status(), c.durationMs(), c.errorMessage()
                ))
                .toList();
        testingRunRepository.saveResults(resultEntities);

        TestPerformanceMetric perfEntity = new TestPerformanceMetric(
                UUID.randomUUID(),
                runId,
                performance.executionTimeMs(),
                performance.cpuPercent(),
                performance.memoryMb(),
                serializeSafe(performance.slowTests()),
                performance.previousDurationMs(),
                performance.deltaMs(),
                performance.trend()
        );
        testingRunRepository.savePerformance(perfEntity);

        return new TestingRunResponse(
                runId.toString(),
                detected.repositoryName(),
                repoUrl,
                detected.branch(),
                detected.framework(),
                detected.language(),
                status,
                parsed.totalTests(),
                parsed.passedTests(),
                parsed.failedTests(),
                parsed.skippedTests(),
                outcome.durationMs(),
                outcome.logs(),
                parsed.cases(),
                performance,
                aiExplanation,
                now
        );
    }

    public List<TestingRunResponse> getRuns() {
        return testingRunRepository.findRecent(20).stream()
                .map(run -> new TestingRunResponse(
                        run.getId().toString(),
                        run.getRepositoryName(),
                        run.getRepositoryUrl(),
                        run.getBranch(),
                        run.getFramework(),
                        run.getLanguage(),
                        run.getStatus(),
                        run.getTotalTests(),
                        run.getPassedTests(),
                        run.getFailedTests(),
                        run.getSkippedTests(),
                        run.getDurationMs(),
                        null,
                        List.of(),
                        null,
                        deserializeExplanation(run.getAiExplanationJson()),
                        run.getCreatedAt()
                ))
                .toList();
    }

    public TestingRunResponse getRun(UUID runId) {
        TestingRun run = testingRunRepository.findById(runId)
                .orElseThrow(() -> new IllegalArgumentException("Testing run not found: " + runId));

        List<TestCaseResultDTO> cases = testingRunRepository.findResultsByRunId(runId).stream()
                .map(r -> new TestCaseResultDTO(
                        r.getTestName(), r.getSuiteName(), r.getStatus(), r.getDurationMs(), r.getErrorMessage()
                ))
                .toList();

        TestPerformanceDTO performance = testingRunRepository.findPerformanceByRunId(runId)
                .map(p -> new TestPerformanceDTO(
                        p.getExecutionTimeMs(),
                        p.getCpuPercent(),
                        p.getMemoryMb(),
                        deserializeSlowTests(p.getSlowTestsJson()),
                        p.getPreviousDurationMs(),
                        p.getDeltaMs(),
                        p.getTrend()
                ))
                .orElse(new TestPerformanceDTO(run.getDurationMs(), 0, 0, List.of(), null, null, "BASELINE"));

        return new TestingRunResponse(
                run.getId().toString(),
                run.getRepositoryName(),
                run.getRepositoryUrl(),
                run.getBranch(),
                run.getFramework(),
                run.getLanguage(),
                run.getStatus(),
                run.getTotalTests(),
                run.getPassedTests(),
                run.getFailedTests(),
                run.getSkippedTests(),
                run.getDurationMs(),
                run.getLogs(),
                cases,
                performance,
                deserializeExplanation(run.getAiExplanationJson()),
                run.getCreatedAt()
        );
    }

    public TestPerformanceDTO getPerformance(UUID runId) {
        return getRun(runId).performance();
    }

    public AIFailureExplanationDTO getExplanation(UUID runId) {
        return getRun(runId).aiExplanation();
    }

    private String serializeSafe(Object obj) {
        if (obj == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            return null;
        }
    }

    private AIFailureExplanationDTO deserializeExplanation(String json) {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            return objectMapper.readValue(json, AIFailureExplanationDTO.class);
        } catch (Exception e) {
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    private List<String> deserializeSlowTests(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, List.class);
        } catch (Exception e) {
            return List.of();
        }
    }
}
