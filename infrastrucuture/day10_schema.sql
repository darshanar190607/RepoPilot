-- Day 10: Security Scanning & Dependency Analysis Schema (Supabase PostgreSQL)

CREATE TABLE IF NOT EXISTS app.security_scans (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    repository_name TEXT NOT NULL,
    repository_url TEXT NOT NULL,
    branch TEXT NOT NULL,
    scan_status TEXT NOT NULL,
    risk_score INTEGER NOT NULL DEFAULT 0,
    critical_count INTEGER NOT NULL DEFAULT 0,
    high_count INTEGER NOT NULL DEFAULT 0,
    medium_count INTEGER NOT NULL DEFAULT 0,
    low_count INTEGER NOT NULL DEFAULT 0,
    total_findings INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS app.security_findings (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    scan_id UUID NOT NULL REFERENCES app.security_scans(id) ON DELETE CASCADE,
    category TEXT NOT NULL,
    severity TEXT NOT NULL,
    title TEXT NOT NULL,
    file_path TEXT,
    line_number INTEGER,
    description TEXT,
    recommendation TEXT,
    package_name TEXT,
    package_version TEXT,
    ecosystem TEXT,
    vulnerability_status TEXT,
    advisory_id TEXT
);

ALTER TABLE app.security_scans ENABLE ROW LEVEL SECURITY;
ALTER TABLE app.security_findings ENABLE ROW LEVEL SECURITY;

CREATE INDEX IF NOT EXISTS idx_security_scans_created_at
    ON app.security_scans(created_at DESC);

CREATE INDEX IF NOT EXISTS idx_security_findings_scan_id
    ON app.security_findings(scan_id);

CREATE INDEX IF NOT EXISTS idx_security_findings_severity
    ON app.security_findings(severity);
