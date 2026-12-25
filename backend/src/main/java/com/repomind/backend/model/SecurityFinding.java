package com.repomind.backend.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * Domain model representing a persisted row in {@code app.security_findings}.
 * Sensitive values are always masked before persistence.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SecurityFinding {
    private UUID id;
    private UUID scanId;
    private String category;
    private String severity;
    private String title;
    private String filePath;
    private Integer lineNumber;
    private String description;
    private String recommendation;
    private String packageName;
    private String packageVersion;
    private String ecosystem;
    private String vulnerabilityStatus;
    private String advisoryId;
}
