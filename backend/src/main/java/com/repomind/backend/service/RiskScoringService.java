package com.repomind.backend.service;

import com.repomind.backend.dto.SecurityFindingDTO;
import com.repomind.backend.dto.SecuritySummaryDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Aggregates findings from all security scanners, classifies severity counts,
 * and computes a transparent weighted repository risk score (0–100).
 */
@Service
public class RiskScoringService {

    private final int riskThreshold;

    public RiskScoringService(@Value("${repomind.security.risk-threshold:50}") int riskThreshold) {
        this.riskThreshold = Math.max(10, riskThreshold);
    }

    public SecuritySummaryDTO summarize(List<SecurityFindingDTO> findings) {
        int critical = 0;
        int high = 0;
        int medium = 0;
        int low = 0;
        for (SecurityFindingDTO f : findings) {
            switch (normalizeSeverity(f.severity())) {
                case "CRITICAL" -> critical++;
                case "HIGH" -> high++;
                case "MEDIUM" -> medium++;
                default -> low++;
            }
        }
        return new SecuritySummaryDTO(critical, high, medium, low);
    }

    public int calculateRiskScore(SecuritySummaryDTO summary) {
        int weightedPoints = (summary.critical() * 10)
                + (summary.high() * 7)
                + (summary.medium() * 4)
                + summary.low();
        int normalized = (int) Math.round((weightedPoints * 100.0) / riskThreshold);
        return Math.min(100, Math.max(0, normalized));
    }

    public List<SecurityFindingDTO> sortBySeverity(List<SecurityFindingDTO> findings) {
        return findings.stream()
                .sorted(Comparator.comparingInt(f -> severityRank(f.severity())))
                .toList();
    }

    private int severityRank(String severity) {
        return switch (normalizeSeverity(severity)) {
            case "CRITICAL" -> 0;
            case "HIGH" -> 1;
            case "MEDIUM" -> 2;
            default -> 3;
        };
    }

    private String normalizeSeverity(String severity) {
        if (severity == null) {
            return "LOW";
        }
        return severity.trim().toUpperCase(Locale.ROOT);
    }
}
