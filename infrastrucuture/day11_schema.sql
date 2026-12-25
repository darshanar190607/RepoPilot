-- Day 11: Automated Testing & Performance Intelligence Schema (Supabase PostgreSQL)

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
);

CREATE TABLE IF NOT EXISTS app.test_results (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    run_id UUID NOT NULL REFERENCES app.testing_runs(id) ON DELETE CASCADE,
    test_name TEXT NOT NULL,
    suite_name TEXT,
    status VARCHAR(32) NOT NULL,
    duration_ms BIGINT NOT NULL DEFAULT 0,
    error_message TEXT
);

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
);

ALTER TABLE app.testing_runs ENABLE ROW LEVEL SECURITY;
ALTER TABLE app.test_results ENABLE ROW LEVEL SECURITY;
ALTER TABLE app.test_performance_metrics ENABLE ROW LEVEL SECURITY;

CREATE INDEX IF NOT EXISTS idx_testing_runs_created_at
    ON app.testing_runs(created_at DESC);

CREATE INDEX IF NOT EXISTS idx_testing_runs_repo_url
    ON app.testing_runs(repository_url);

CREATE INDEX IF NOT EXISTS idx_test_results_run_id
    ON app.test_results(run_id);

CREATE INDEX IF NOT EXISTS idx_test_perf_run_id
    ON app.test_performance_metrics(run_id);
