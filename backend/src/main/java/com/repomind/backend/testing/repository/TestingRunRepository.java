package com.repomind.backend.testing.repository;

import com.repomind.backend.testing.entity.TestPerformanceMetric;
import com.repomind.backend.testing.entity.TestResultEntity;
import com.repomind.backend.testing.entity.TestingRun;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * JDBC persistence for {@code app.testing_runs}, {@code app.test_results},
 * and {@code app.test_performance_metrics}.
 */
@Repository
@RequiredArgsConstructor
public class TestingRunRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<TestingRun> RUN_MAPPER = (rs, rowNum) -> new TestingRun(
            UUID.fromString(rs.getString("id")),
            rs.getString("repository_name"),
            rs.getString("repository_url"),
            rs.getString("branch"),
            rs.getString("framework"),
            rs.getString("language"),
            rs.getString("status"),
            rs.getInt("total_tests"),
            rs.getInt("passed_tests"),
            rs.getInt("failed_tests"),
            rs.getInt("skipped_tests"),
            rs.getLong("duration_ms"),
            rs.getString("logs"),
            rs.getString("ai_explanation"),
            rs.getObject("created_at", OffsetDateTime.class)
    );

    private static final RowMapper<TestResultEntity> RESULT_MAPPER = (rs, rowNum) -> new TestResultEntity(
            UUID.fromString(rs.getString("id")),
            UUID.fromString(rs.getString("run_id")),
            rs.getString("test_name"),
            rs.getString("suite_name"),
            rs.getString("status"),
            rs.getLong("duration_ms"),
            rs.getString("error_message")
    );

    private static final RowMapper<TestPerformanceMetric> PERF_MAPPER = (rs, rowNum) -> {
        long prevVal = rs.getLong("previous_duration_ms");
        Long prev = rs.wasNull() ? null : prevVal;
        long deltaVal = rs.getLong("delta_ms");
        Long delta = rs.wasNull() ? null : deltaVal;
        return new TestPerformanceMetric(
                UUID.fromString(rs.getString("id")),
                UUID.fromString(rs.getString("run_id")),
                rs.getLong("execution_time_ms"),
                rs.getDouble("cpu_percent"),
                rs.getDouble("memory_mb"),
                rs.getString("slow_tests"),
                prev,
                delta,
                rs.getString("trend")
        );
    };

    @PostConstruct
    void initTables() {
        try {
            jdbcTemplate.execute("""
                    CREATE TABLE IF NOT EXISTS app.testing_runs (
                        id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                        repository_name TEXT NOT NULL,
                        repository_url TEXT NOT NULL,
                        branch TEXT NOT NULL,
                        framework VARCHAR(64) NOT NULL,
                        language VARCHAR(64),
                        status VARCHAR(32) NOT NULL,
                        total_tests INTEGER NOT NULL DEFAULT 0,
                        passed_tests INTEGER NOT NULL DEFAULT 0,
                        failed_tests INTEGER NOT NULL DEFAULT 0,
                        skipped_tests INTEGER NOT NULL DEFAULT 0,
                        duration_ms BIGINT NOT NULL DEFAULT 0,
                        logs TEXT,
                        ai_explanation TEXT,
                        created_at TIMESTAMPTZ DEFAULT NOW()
                    )
                    """);
            jdbcTemplate.execute("""
                    CREATE TABLE IF NOT EXISTS app.test_results (
                        id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                        run_id UUID NOT NULL REFERENCES app.testing_runs(id) ON DELETE CASCADE,
                        test_name TEXT NOT NULL,
                        suite_name TEXT,
                        status VARCHAR(32) NOT NULL,
                        duration_ms BIGINT NOT NULL DEFAULT 0,
                        error_message TEXT
                    )
                    """);
            jdbcTemplate.execute("""
                    CREATE TABLE IF NOT EXISTS app.test_performance_metrics (
                        id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                        run_id UUID NOT NULL REFERENCES app.testing_runs(id) ON DELETE CASCADE,
                        execution_time_ms BIGINT NOT NULL DEFAULT 0,
                        cpu_percent DOUBLE PRECISION NOT NULL DEFAULT 0,
                        memory_mb DOUBLE PRECISION NOT NULL DEFAULT 0,
                        slow_tests TEXT,
                        previous_duration_ms BIGINT,
                        delta_ms BIGINT,
                        trend VARCHAR(32)
                    )
                    """);
        } catch (Exception ignored) {
            // Non-fatal if DB permissions restrict DDL
        }
    }

    public TestingRun saveRun(TestingRun run) {
        if (run.getId() == null) {
            run.setId(UUID.randomUUID());
        }
        if (run.getCreatedAt() == null) {
            run.setCreatedAt(OffsetDateTime.now());
        }
        jdbcTemplate.update("""
                        INSERT INTO app.testing_runs
                        (id, repository_name, repository_url, branch, framework, language, status,
                         total_tests, passed_tests, failed_tests, skipped_tests, duration_ms, logs, ai_explanation, created_at)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                        """,
                run.getId(), run.getRepositoryName(), run.getRepositoryUrl(), run.getBranch(),
                run.getFramework(), run.getLanguage(), run.getStatus(),
                run.getTotalTests(), run.getPassedTests(), run.getFailedTests(), run.getSkippedTests(),
                run.getDurationMs(), run.getLogs(), run.getAiExplanationJson(), run.getCreatedAt()
        );
        return run;
    }

    public void saveResults(List<TestResultEntity> results) {
        if (results == null || results.isEmpty()) {
            return;
        }
        String sql = """
                INSERT INTO app.test_results (id, run_id, test_name, suite_name, status, duration_ms, error_message)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        for (TestResultEntity r : results) {
            if (r.getId() == null) {
                r.setId(UUID.randomUUID());
            }
            jdbcTemplate.update(sql, r.getId(), r.getRunId(), r.getTestName(), r.getSuiteName(),
                    r.getStatus(), r.getDurationMs(), r.getErrorMessage());
        }
    }

    public void savePerformance(TestPerformanceMetric metric) {
        if (metric.getId() == null) {
            metric.setId(UUID.randomUUID());
        }
        jdbcTemplate.update("""
                        INSERT INTO app.test_performance_metrics
                        (id, run_id, execution_time_ms, cpu_percent, memory_mb, slow_tests, previous_duration_ms, delta_ms, trend)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                        """,
                metric.getId(), metric.getRunId(), metric.getExecutionTimeMs(),
                metric.getCpuPercent(), metric.getMemoryMb(), metric.getSlowTestsJson(),
                metric.getPreviousDurationMs(), metric.getDeltaMs(), metric.getTrend()
        );
    }

    public Optional<TestingRun> findById(UUID id) {
        return jdbcTemplate.query("SELECT * FROM app.testing_runs WHERE id = ?", RUN_MAPPER, id)
                .stream().findFirst();
    }

    public List<TestingRun> findRecent(int limit) {
        return jdbcTemplate.query("SELECT * FROM app.testing_runs ORDER BY created_at DESC LIMIT ?", RUN_MAPPER, limit);
    }

    public Optional<TestingRun> findPreviousRunForRepo(String repositoryUrl, UUID excludeRunId) {
        return jdbcTemplate.query(
                "SELECT * FROM app.testing_runs WHERE repository_url = ? AND id <> ? ORDER BY created_at DESC LIMIT 1",
                RUN_MAPPER, repositoryUrl, excludeRunId
        ).stream().findFirst();
    }

    public List<TestResultEntity> findResultsByRunId(UUID runId) {
        return jdbcTemplate.query("SELECT * FROM app.test_results WHERE run_id = ?", RESULT_MAPPER, runId);
    }

    public Optional<TestPerformanceMetric> findPerformanceByRunId(UUID runId) {
        return jdbcTemplate.query("SELECT * FROM app.test_performance_metrics WHERE run_id = ?", PERF_MAPPER, runId)
                .stream().findFirst();
    }
}
