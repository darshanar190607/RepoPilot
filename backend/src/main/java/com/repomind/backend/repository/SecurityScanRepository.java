package com.repomind.backend.repository;

import com.repomind.backend.model.SecurityScan;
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
 * JDBC repository for {@code app.security_scans} in Supabase PostgreSQL.
 */
@Repository
@RequiredArgsConstructor
public class SecurityScanRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<SecurityScan> ROW_MAPPER = (rs, rowNum) -> new SecurityScan(
            UUID.fromString(rs.getString("id")),
            rs.getString("repository_name"),
            rs.getString("repository_url"),
            rs.getString("branch"),
            rs.getString("scan_status"),
            rs.getInt("risk_score"),
            rs.getInt("critical_count"),
            rs.getInt("high_count"),
            rs.getInt("medium_count"),
            rs.getInt("low_count"),
            rs.getInt("total_findings"),
            rs.getObject("created_at", OffsetDateTime.class)
    );

    @PostConstruct
    void initTables() {
        try {
            jdbcTemplate.execute("""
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
                    )
                    """);
            jdbcTemplate.execute("""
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
                    )
                    """);
        } catch (Exception ignored) {
            // Non-fatal if DB permissions restrict DDL or during offline tests
        }
    }

    public SecurityScan save(SecurityScan scan) {
        if (scan.getId() == null) {
            scan.setId(UUID.randomUUID());
        }
        if (scan.getCreatedAt() == null) {
            scan.setCreatedAt(OffsetDateTime.now());
        }
        jdbcTemplate.update("""
                        INSERT INTO app.security_scans
                        (id, repository_name, repository_url, branch, scan_status, risk_score,
                         critical_count, high_count, medium_count, low_count, total_findings, created_at)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                        """,
                scan.getId(),
                scan.getRepositoryName(),
                scan.getRepositoryUrl(),
                scan.getBranch(),
                scan.getScanStatus(),
                scan.getRiskScore(),
                scan.getCriticalCount(),
                scan.getHighCount(),
                scan.getMediumCount(),
                scan.getLowCount(),
                scan.getTotalFindings(),
                scan.getCreatedAt()
        );
        return scan;
    }

    public Optional<SecurityScan> findById(UUID id) {
        List<SecurityScan> rows = jdbcTemplate.query(
                "SELECT * FROM app.security_scans WHERE id = ?",
                ROW_MAPPER,
                id
        );
        return rows.stream().findFirst();
    }

    public List<SecurityScan> findRecent(int limit) {
        return jdbcTemplate.query(
                "SELECT * FROM app.security_scans ORDER BY created_at DESC LIMIT ?",
                ROW_MAPPER,
                limit
        );
    }
}
