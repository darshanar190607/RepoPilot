package com.repomind.backend.scanner;

import com.repomind.backend.dto.SecurityFindingDTO;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Scans source and configuration files for exposed credentials using regex rules,
 * filename context, and Shannon entropy analysis. Always masks matched secrets.
 */
@Component
public class SecretPatternScanner {

    private static final Pattern AWS_ACCESS_KEY = Pattern.compile("\\b(AKIA[0-9A-Z]{16})\\b");
    private static final Pattern GITHUB_TOKEN = Pattern.compile("\\b((?:ghp|gho|ghu|ghs)_[A-Za-z0-9]{20,}|github_pat_[A-Za-z0-9_]{20,})\\b");
    private static final Pattern PRIVATE_KEY_HEADER = Pattern.compile("-----BEGIN (?:RSA |EC |DSA |OPENSSH |PGP )?PRIVATE KEY-----");
    private static final Pattern JWT_TOKEN = Pattern.compile("\\b(eyJ[A-Za-z0-9_-]{10,}\\.eyJ[A-Za-z0-9_-]{10,}\\.[A-Za-z0-9_-]{10,})\\b");
    private static final Pattern DB_URL_CREDENTIAL = Pattern.compile(
            "(?i)(?:postgres(?:ql)?|mysql|mongodb(?:\\+srv)?|redis)://[^\\s:/'\"]+:([^\\s@/'\"]+)@[^\\s'\"]+"
    );
    private static final Pattern GENERIC_SECRET_ASSIGNMENT = Pattern.compile(
            "(?i)\\b(api_key|apikey|secret_key|aws_secret_access_key|secret|password|passwd|pwd|auth_token|access_token|private_key|client_secret|db_password|token)\\b\\s*[:=]\\s*['\"]?([^\\s'\"#;,}{]+)"
    );

    public List<SecurityFindingDTO> scanFile(String filePath, String content) {
        List<SecurityFindingDTO> findings = new ArrayList<>();
        if (content == null || content.isBlank()) {
            return findings;
        }

        String lowerPath = filePath.toLowerCase(Locale.ROOT);
        boolean isExampleFile = lowerPath.endsWith(".example") || lowerPath.endsWith(".sample") || lowerPath.endsWith(".template");
        if (isExampleFile) {
            return findings;
        }

        String[] lines = content.split("\\R");
        for (int i = 0; i < lines.length; i++) {
            int lineNumber = i + 1;
            String line = lines[i];
            if (line.isBlank() || line.trim().startsWith("//") || line.trim().startsWith("# ")) {
                continue;
            }

            if (PRIVATE_KEY_HEADER.matcher(line).find()) {
                findings.add(createFinding(
                        "CRITICAL",
                        "Exposed Private Key",
                        filePath,
                        lineNumber,
                        "PEM private key header detected in repository.",
                        "Remove the private key from Git history, rotate the key pair, and load keys from a secret manager."
                ));
                continue;
            }

            Matcher awsMatcher = AWS_ACCESS_KEY.matcher(line);
            if (awsMatcher.find()) {
                findings.add(createFinding(
                        "CRITICAL",
                        "Exposed AWS Access Key",
                        filePath,
                        lineNumber,
                        "AWS Access Key ID (" + maskSecret(awsMatcher.group(1)) + ") detected.",
                        "Revoke the IAM access key immediately in AWS IAM and use IAM roles or environment secrets."
                ));
                continue;
            }

            Matcher ghMatcher = GITHUB_TOKEN.matcher(line);
            if (ghMatcher.find()) {
                findings.add(createFinding(
                        "CRITICAL",
                        "Exposed GitHub Token",
                        filePath,
                        lineNumber,
                        "GitHub personal/app token (" + maskSecret(ghMatcher.group(1)) + ") detected.",
                        "Revoke the token in GitHub Developer Settings and store tokens in CI/CD or environment secrets."
                ));
                continue;
            }

            Matcher dbMatcher = DB_URL_CREDENTIAL.matcher(line);
            if (dbMatcher.find() && !isPlaceholder(dbMatcher.group(1))) {
                findings.add(createFinding(
                        "CRITICAL",
                        "Exposed Database Credential",
                        filePath,
                        lineNumber,
                        "Database connection string with embedded password (" + maskSecret(dbMatcher.group(1)) + ") detected.",
                        "Move database credentials to environment variables or a secret manager and rotate the database password."
                ));
                continue;
            }

            Matcher jwtMatcher = JWT_TOKEN.matcher(line);
            if (jwtMatcher.find()) {
                findings.add(createFinding(
                        "HIGH",
                        "Hardcoded JWT Token",
                        filePath,
                        lineNumber,
                        "JWT-formatted token (" + maskSecret(jwtMatcher.group(1)) + ") found in source.",
                        "Remove hardcoded bearer/JWT tokens and generate or inject tokens at runtime."
                ));
                continue;
            }

            Matcher genericMatcher = GENERIC_SECRET_ASSIGNMENT.matcher(line);
            if (genericMatcher.find()) {
                String key = genericMatcher.group(1);
                String value = genericMatcher.group(2);
                if (isPlaceholder(value) || value.length() < 6) {
                    continue;
                }
                boolean highRiskFile = lowerPath.endsWith(".env") || lowerPath.contains(".env.")
                        || lowerPath.endsWith("application.properties") || lowerPath.endsWith("application.yml");
                boolean highEntropy = shannonEntropy(value) >= 3.8 && value.length() >= 16;
                String severity = (highRiskFile || highEntropy) ? "CRITICAL" : "HIGH";
                findings.add(createFinding(
                        severity,
                        "Potential Exposed Secret (" + key + ")",
                        filePath,
                        lineNumber,
                        "Sensitive assignment for '" + key + "' with masked value " + maskSecret(value) + ".",
                        "Remove the hardcoded credential, rotate the exposed key, and inject it via environment variables."
                ));
            }
        }
        return findings;
    }

    static String maskSecret(String secret) {
        if (secret == null || secret.isEmpty()) {
            return "****";
        }
        if (secret.length() <= 6) {
            return "****";
        }
        if (secret.length() <= 10) {
            return secret.substring(0, 2) + "****" + secret.substring(secret.length() - 2);
        }
        return secret.substring(0, 4) + "****" + secret.substring(secret.length() - 4);
    }

    static double shannonEntropy(String input) {
        if (input == null || input.isEmpty()) {
            return 0.0;
        }
        Map<Character, Integer> counts = new HashMap<>();
        for (char c : input.toCharArray()) {
            counts.merge(c, 1, Integer::sum);
        }
        double entropy = 0.0;
        int len = input.length();
        for (int count : counts.values()) {
            double p = (double) count / len;
            entropy -= p * (Math.log(p) / Math.log(2));
        }
        return entropy;
    }

    private boolean isPlaceholder(String value) {
        String lower = value.toLowerCase(Locale.ROOT);
        return lower.startsWith("${")
                || lower.startsWith("<")
                || lower.startsWith("process.env")
                || lower.startsWith("import.meta.env")
                || lower.contains("example")
                || lower.contains("placeholder")
                || lower.contains("changeme")
                || lower.contains("your_")
                || lower.contains("dummy")
                || lower.equals("null")
                || lower.equals("true")
                || lower.equals("false")
                || lower.matches("\\*+");
    }

    private SecurityFindingDTO createFinding(
            String severity,
            String title,
            String filePath,
            int lineNumber,
            String description,
            String recommendation
    ) {
        return new SecurityFindingDTO(
                UUID.randomUUID().toString(),
                "SECRET",
                severity,
                title,
                filePath,
                lineNumber,
                description,
                recommendation,
                null
        );
    }
}
