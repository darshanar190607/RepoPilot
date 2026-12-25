package com.repomind.backend.scanner;

import com.repomind.backend.dto.SecurityFindingDTO;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Scans DevOps and application configuration files (Dockerfile, docker-compose,
 * Kubernetes manifests, application.properties, .gitignore, Terraform) for security misconfigurations.
 */
@Component
public class DockerConfigScanner {

    public List<SecurityFindingDTO> scanFile(String filePath, String content) {
        if (content == null || content.isBlank()) {
            return List.of();
        }
        String lowerPath = filePath.toLowerCase(Locale.ROOT);
        String fileName = lowerPath.contains("/") ? lowerPath.substring(lowerPath.lastIndexOf('/') + 1) : lowerPath;

        if (fileName.equals("dockerfile") || fileName.startsWith("dockerfile.")) {
            return scanDockerfile(filePath, content);
        }
        if (fileName.startsWith("docker-compose") && (fileName.endsWith(".yml") || fileName.endsWith(".yaml"))) {
            return scanDockerCompose(filePath, content);
        }
        if (fileName.endsWith(".yml") || fileName.endsWith(".yaml")) {
            return scanKubernetesOrYaml(filePath, content);
        }
        if (fileName.equals("application.properties") || fileName.startsWith("application-")) {
            return scanSpringProperties(filePath, content);
        }
        if (fileName.equals(".gitignore")) {
            return scanGitignore(filePath, content);
        }
        if (fileName.endsWith(".tf")) {
            return scanTerraform(filePath, content);
        }
        return List.of();
    }

    private List<SecurityFindingDTO> scanDockerfile(String filePath, String content) {
        List<SecurityFindingDTO> findings = new ArrayList<>();
        String[] lines = content.split("\\R");
        boolean hasNonRootUser = false;

        for (int i = 0; i < lines.length; i++) {
            String trimmed = lines[i].trim();
            String upper = trimmed.toUpperCase(Locale.ROOT);
            int lineNum = i + 1;

            if (upper.startsWith("USER ")) {
                String userArg = trimmed.substring(5).trim().toLowerCase(Locale.ROOT);
                if (!userArg.equals("root") && !userArg.equals("0")) {
                    hasNonRootUser = true;
                } else {
                    findings.add(finding("HIGH", "Dockerfile Explicitly Runs as Root", filePath, lineNum,
                            "Container sets 'USER root', granting full privileges inside the container.",
                            "Create and switch to a non-root user (e.g., 'USER node' or 'USER 1000:1000')."));
                }
            }
            if (upper.startsWith("FROM ") && upper.contains(":LATEST")) {
                findings.add(finding("LOW", "Unpinned ':latest' Base Image Tag", filePath, lineNum,
                        "Using ':latest' makes builds non-reproducible and can pull unexpected breaking or vulnerable layers.",
                        "Pin the base image to a specific version or digest (e.g., node:20-alpine)."));
            }
            if (upper.startsWith("ADD ") && (trimmed.contains("http://") || trimmed.contains("https://"))) {
                findings.add(finding("MEDIUM", "Remote URL Used with ADD Instruction", filePath, lineNum,
                        "'ADD' with remote URLs does not verify checksums and can introduce untrusted artifacts.",
                        "Use 'curl' or 'wget' inside a RUN step with SHA256 checksum verification, or use 'COPY' for local files."));
            }
            if (trimmed.contains("chmod 777")) {
                findings.add(finding("MEDIUM", "Overly Permissive File Permissions (chmod 777)", filePath, lineNum,
                        "Granting world-writable permissions weakens container filesystem isolation.",
                        "Restrict permissions to the minimum required (e.g., chmod 750 or 644)."));
            }
        }

        if (!hasNonRootUser) {
            findings.add(finding("MEDIUM", "Missing Non-Root USER in Dockerfile", filePath, 1,
                    "No non-root USER instruction found; the container defaults to running as root.",
                    "Add a non-root USER directive (e.g., 'USER node' or 'USER 1000:1000') before CMD/ENTRYPOINT."));
        }
        return findings;
    }

    private List<SecurityFindingDTO> scanDockerCompose(String filePath, String content) {
        List<SecurityFindingDTO> findings = new ArrayList<>();
        String[] lines = content.split("\\R");
        for (int i = 0; i < lines.length; i++) {
            String lower = lines[i].trim().toLowerCase(Locale.ROOT);
            int lineNum = i + 1;
            if (lower.matches("privileged\\s*:\\s*true")) {
                findings.add(finding("HIGH", "Privileged Container in Docker Compose", filePath, lineNum,
                        "Running a service with 'privileged: true' disables container isolation and grants host kernel capabilities.",
                        "Remove 'privileged: true' and grant only specific capabilities with 'cap_add' if strictly required."));
            }
            if (lower.matches("network_mode\\s*:\\s*[\"']?host[\"']?")) {
                findings.add(finding("MEDIUM", "Host Network Mode Enabled", filePath, lineNum,
                        "'network_mode: host' shares the host network stack and bypasses Docker network isolation.",
                        "Use a bridge network and explicitly map only required ports."));
            }
            if (lower.contains("/var/run/docker.sock")) {
                findings.add(finding("HIGH", "Docker Socket Mounted Inside Container", filePath, lineNum,
                        "Mounting '/var/run/docker.sock' gives the container root-equivalent control over the host Docker daemon.",
                        "Avoid mounting the Docker socket into application containers."));
            }
        }
        return findings;
    }

    private List<SecurityFindingDTO> scanKubernetesOrYaml(String filePath, String content) {
        String lowerContent = content.toLowerCase(Locale.ROOT);
        if (!lowerContent.contains("apiversion:") || !lowerContent.contains("kind:")) {
            return List.of();
        }
        List<SecurityFindingDTO> findings = new ArrayList<>();
        String[] lines = content.split("\\R");
        for (int i = 0; i < lines.length; i++) {
            String lower = lines[i].trim().toLowerCase(Locale.ROOT);
            int lineNum = i + 1;
            if (lower.matches("privileged\\s*:\\s*true")) {
                findings.add(finding("CRITICAL", "Privileged Kubernetes Container", filePath, lineNum,
                        "Pod/Container specifies 'privileged: true', allowing full host device and kernel access.",
                        "Set 'securityContext.privileged: false' and drop unnecessary Linux capabilities."));
            }
            if (lower.matches("allowprivilegeescalation\\s*:\\s*true")) {
                findings.add(finding("HIGH", "Privilege Escalation Allowed in Kubernetes", filePath, lineNum,
                        "'allowPrivilegeEscalation: true' permits processes to gain more privileges than their parent.",
                        "Set 'securityContext.allowPrivilegeEscalation: false'."));
            }
            if (lower.matches("runasuser\\s*:\\s*0\\b")) {
                findings.add(finding("HIGH", "Kubernetes Pod Configured to Run as Root (UID 0)", filePath, lineNum,
                        "'runAsUser: 0' runs the container workload as root.",
                        "Set 'runAsNonRoot: true' and configure a non-zero 'runAsUser'."));
            }
        }
        if ((lowerContent.contains("kind: deployment") || lowerContent.contains("kind: pod"))
                && !lowerContent.contains("securitycontext:")) {
            findings.add(finding("MEDIUM", "Missing Kubernetes securityContext", filePath, 1,
                    "Workload manifest does not define a pod or container securityContext.",
                    "Add 'securityContext' with 'runAsNonRoot: true' and 'allowPrivilegeEscalation: false'."));
        }
        return findings;
    }

    private List<SecurityFindingDTO> scanSpringProperties(String filePath, String content) {
        List<SecurityFindingDTO> findings = new ArrayList<>();
        String[] lines = content.split("\\R");
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String lower = line.toLowerCase(Locale.ROOT);
            int lineNum = i + 1;
            if (lower.startsWith("management.endpoints.web.exposure.include=*")) {
                findings.add(finding("MEDIUM", "All Spring Actuator Endpoints Exposed", filePath, lineNum,
                        "Exposing '*' actuator endpoints can leak environment, beans, and heapdump diagnostics.",
                        "Restrict exposed endpoints to 'health,info' in production."));
            }
            if (lower.contains("ddl-auto=create-drop") || lower.contains("ddl-auto=create")) {
                findings.add(finding("MEDIUM", "Destructive Hibernate DDL Auto Setting", filePath, lineNum,
                        "Setting 'ddl-auto' to create or create-drop can wipe production data on restart.",
                        "Use 'validate' or 'none' with versioned SQL migrations."));
            }
        }
        return findings;
    }

    private List<SecurityFindingDTO> scanGitignore(String filePath, String content) {
        List<SecurityFindingDTO> findings = new ArrayList<>();
        String lower = content.toLowerCase(Locale.ROOT);
        if (!lower.contains(".env")) {
            findings.add(finding("LOW", "Missing .env Exclusion in .gitignore", filePath, 1,
                    "'.gitignore' does not explicitly ignore '.env' files, increasing risk of accidental credential commits.",
                    "Add '.env' and '.env.*' (excluding '.env.example') to '.gitignore'."));
        }
        return findings;
    }

    private List<SecurityFindingDTO> scanTerraform(String filePath, String content) {
        List<SecurityFindingDTO> findings = new ArrayList<>();
        String[] lines = content.split("\\R");
        for (int i = 0; i < lines.length; i++) {
            String lower = lines[i].trim().toLowerCase(Locale.ROOT);
            int lineNum = i + 1;
            if (lower.contains("0.0.0.0/0")) {
                findings.add(finding("HIGH", "Open CIDR Block (0.0.0.0/0) in Terraform", filePath, lineNum,
                        "Allowing ingress from '0.0.0.0/0' exposes the resource to the entire internet.",
                        "Restrict CIDR blocks to trusted VPC subnets or specific IP ranges."));
            }
            if (lower.contains("publicly_accessible") && lower.contains("true")) {
                findings.add(finding("HIGH", "Publicly Accessible Resource in Terraform", filePath, lineNum,
                        "'publicly_accessible = true' exposes database or compute resources to public networks.",
                        "Set 'publicly_accessible = false' and place resources inside private subnets."));
            }
            if (lower.contains("encrypted") && lower.contains("false")) {
                findings.add(finding("MEDIUM", "Encryption Disabled in Terraform Resource", filePath, lineNum,
                        "Storage or volume resource has 'encrypted = false'.",
                        "Enable encryption at rest ('encrypted = true')."));
            }
        }
        return findings;
    }

    private SecurityFindingDTO finding(
            String severity,
            String title,
            String filePath,
            int lineNumber,
            String description,
            String recommendation
    ) {
        return new SecurityFindingDTO(
                UUID.randomUUID().toString(),
                "CONFIG",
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
