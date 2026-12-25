package com.repomind.backend.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Domain model representing a persisted row in {@code app.security_scans}.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SecurityScan {
    private UUID id;
    private String repositoryName;
    private String repositoryUrl;
    private String branch;
    private String scanStatus;
    private int riskScore;
    private int criticalCount;
    private int highCount;
    private int mediumCount;
    private int lowCount;
    private int totalFindings;
    private OffsetDateTime createdAt;
}
