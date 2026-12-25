package com.repomind.backend.repository;

import com.repomind.backend.model.SecurityFinding;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * JDBC repository for {@code app.security_findings} in Supabase PostgreSQL.
 */
@Repository
@RequiredArgsConstructor
public class SecurityFindingRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<SecurityFinding> ROW_MAPPER = (rs, rowNum) -> {
        int lineVal = rs.getInt("line_number");
        Integer lineNumber = rs.wasNull() ? null : lineVal;
        return new SecurityFinding(
                UUID.fromString(rs.getString("id")),
                UUID.fromString(rs.getString("scan_id")),
                rs.getString("category"),
                rs.getString("severity"),
                rs.getString("title"),
                rs.getString("file_path"),
                lineNumber,
                rs.getString("description"),
                rs.getString("recommendation"),
                rs.getString("package_name"),
                rs.getString("package_version"),
                rs.getString("ecosystem"),
                rs.getString("vulnerability_status"),
                rs.getString("advisory_id")
        );
    };

    public void saveAll(List<SecurityFinding> findings) {
        if (findings == null || findings.isEmpty()) {
            return;
        }
        String sql = """
                INSERT INTO app.security_findings
                (id, scan_id, category, severity, title, file_path, line_number, description,
                 recommendation, package_name, package_version, ecosystem, vulnerability_status, advisory_id)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        for (SecurityFinding finding : findings) {
            if (finding.getId() == null) {
                finding.setId(UUID.randomUUID());
            }
            jdbcTemplate.update(
                    sql,
                    finding.getId(),
                    finding.getScanId(),
                    finding.getCategory(),
                    finding.getSeverity(),
                    finding.getTitle(),
                    finding.getFilePath(),
                    finding.getLineNumber(),
                    finding.getDescription(),
                    finding.getRecommendation(),
                    finding.getPackageName(),
                    finding.getPackageVersion(),
                    finding.getEcosystem(),
                    finding.getVulnerabilityStatus(),
                    finding.getAdvisoryId()
            );
        }
    }

    public List<SecurityFinding> findByScanId(UUID scanId) {
        return jdbcTemplate.query(
                "SELECT * FROM app.security_findings WHERE scan_id = ?",
                ROW_MAPPER,
                scanId
        );
    }
}
