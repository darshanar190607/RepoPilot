-- Day 7: Supabase PostgreSQL Schema & Reconciliation
-- 1. Create app.repositories table
CREATE TABLE IF NOT EXISTS app.repositories (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    repo_url TEXT NOT NULL UNIQUE,
    repo_name VARCHAR(255) NOT NULL,
    owner VARCHAR(255),
    default_branch VARCHAR(255),
    language VARCHAR(100),
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- Enable Row Level Security on app.repositories (matches app.repo_analyses)
ALTER TABLE app.repositories ENABLE ROW LEVEL SECURITY;

-- 2. Backfill app.repositories from existing app.repo_analyses rows
INSERT INTO app.repositories (repo_url, repo_name, owner, created_at)
SELECT
    ra.repo_url,
    COALESCE(NULLIF(ra.repo_name, ''), split_part(regexp_replace(ra.repo_url, '^https?://(www\.)?github\.com/', ''), '/', 2)),
    NULLIF(split_part(regexp_replace(ra.repo_url, '^https?://(www\.)?github\.com/', ''), '/', 1), ''),
    COALESCE(ra.created_at, NOW())
FROM app.repo_analyses ra
WHERE ra.repo_url IS NOT NULL
ON CONFLICT (repo_url) DO NOTHING;

-- 3. Reconcile app.repo_analyses columns & constraints
ALTER TABLE app.repo_analyses
    ADD COLUMN IF NOT EXISTS repository_id UUID,
    ADD COLUMN IF NOT EXISTS commit_sha VARCHAR(100);

-- Rename legacy columns to match Day 7 target schema if present
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = 'app' AND table_name = 'repo_analyses' AND column_name = 'analysis_status'
    ) AND NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = 'app' AND table_name = 'repo_analyses' AND column_name = 'status'
    ) THEN
        ALTER TABLE app.repo_analyses RENAME COLUMN analysis_status TO status;
    END IF;

    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = 'app' AND table_name = 'repo_analyses' AND column_name = 'analysis_result'
    ) AND NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = 'app' AND table_name = 'repo_analyses' AND column_name = 'result'
    ) THEN
        ALTER TABLE app.repo_analyses RENAME COLUMN analysis_result TO result;
    END IF;
END $$;

-- Link existing analyses to app.repositories
UPDATE app.repo_analyses ra
SET repository_id = r.id
FROM app.repositories r
WHERE ra.repo_url = r.repo_url
  AND ra.repository_id IS NULL;

-- Ensure status has a default and NOT NULL constraint
UPDATE app.repo_analyses SET status = 'PENDING' WHERE status IS NULL;
ALTER TABLE app.repo_analyses
    ALTER COLUMN status SET DEFAULT 'PENDING',
    ALTER COLUMN status SET NOT NULL,
    ALTER COLUMN repository_id SET NOT NULL,
    ALTER COLUMN created_at SET DEFAULT NOW();

-- Drop unique constraint on repo_analyses.repo_url so multiple analyses per repo are supported
ALTER TABLE app.repo_analyses DROP CONSTRAINT IF EXISTS uq_repo_analyses_repo_url;

-- Add foreign key to app.repositories
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.table_constraints
        WHERE table_schema = 'app'
          AND table_name = 'repo_analyses'
          AND constraint_name = 'fk_repo_analyses_repository_id'
    ) THEN
        ALTER TABLE app.repo_analyses
            ADD CONSTRAINT fk_repo_analyses_repository_id
            FOREIGN KEY (repository_id)
            REFERENCES app.repositories(id)
            ON DELETE CASCADE;
    END IF;
END $$;

-- 4. Indexes for faster history retrieval
CREATE INDEX IF NOT EXISTS idx_repo_analyses_repository_id
    ON app.repo_analyses(repository_id);

CREATE INDEX IF NOT EXISTS idx_repo_analyses_created_at
    ON app.repo_analyses(created_at DESC);
