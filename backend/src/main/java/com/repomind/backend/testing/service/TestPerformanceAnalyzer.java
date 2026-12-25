package com.repomind.backend.testing.service;

import com.repomind.backend.testing.dto.TestCaseResultDTO;
import com.repomind.backend.testing.dto.TestPerformanceDTO;
import com.repomind.backend.testing.entity.TestingRun;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Analyzes test execution duration, resource consumption, slow tests,
 * and performance deltas compared to the previous run for the same repository.
 */
@Service
public class TestPerformanceAnalyzer {

    private static final long SLOW_TEST_THRESHOLD_MS = 1000L;

    public TestPerformanceDTO analyze(
            long executionTimeMs,
            double cpuPercent,
            double memoryMb,
            List<TestCaseResultDTO> cases,
            Optional<TestingRun> previousRun
    ) {
        List<String> slowTests = cases.stream()
                .filter(c -> c.durationMs() >= SLOW_TEST_THRESHOLD_MS)
                .sorted(Comparator.comparingLong(TestCaseResultDTO::durationMs).reversed())
                .limit(5)
                .map(c -> c.testName() + " (" + c.durationMs() + " ms)")
                .toList();

        Long prevDuration = previousRun.map(TestingRun::getDurationMs).orElse(null);
        Long deltaMs = prevDuration != null ? (executionTimeMs - prevDuration) : null;
        String trend;
        if (deltaMs == null) {
            trend = "BASELINE";
        } else if (deltaMs < -150) {
            trend = "FASTER";
        } else if (deltaMs > 150) {
            trend = "SLOWER";
        } else {
            trend = "STABLE";
        }

        return new TestPerformanceDTO(
                executionTimeMs,
                cpuPercent,
                memoryMb,
                slowTests,
                prevDuration,
                deltaMs,
                trend
        );
    }
}
