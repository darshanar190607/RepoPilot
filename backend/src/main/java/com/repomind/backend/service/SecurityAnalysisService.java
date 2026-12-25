package com.repomind.backend.service;

import com.repomind.backend.dto.DependencyFindingDTO;
import com.repomind.backend.dto.RepositoryFileDto;
import com.repomind.backend.dto.SecurityFindingDTO;
import com.repomind.backend.dto.SecurityScanRequest;
import com.repomind.backend.dto.SecurityScanResponse;
import com.repomind.backend.dto.SecuritySummaryDTO;
import com.repomind.backend.model.SecurityFinding;
import com.repomind.backend.model.SecurityScan;
import com.repomind.backend.repository.SecurityFindingRepository;
import com.repomind.backend.repository.SecurityScanRepository;
import com.repomind.backend.service.GitHubClientService.GitHubTreeResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Coordinates static security scanning (dependency vulnerabilities, exposed secrets,
 * and DevOps/config misconfigurations) and persists sanitized reports in PostgreSQL.
 */
@Service
@RequiredArgsConstructor
public class SecurityAnalysisService {

    private static final int MAX_SCANNED_FILES = 120;
    private static final long MAX_SCAN_FILE_BYTES = 350L * 1024L;
    private static final Set<String> EXCLUDED_DIRS = Set.of(
            ".git", "node_modules", "target", "build", "dist", "out", "vendor", "__pycache__", ".next", ".venv", "venv"
    );
    private static final Set<String> SCANNABLE_EXTENSIONS = Set.of(
            "java", "js", "jsx", "ts", "tsx", "py", "go", "rb", "php",
            "json", "xml", "yml", "yaml", "properties", "env", "tf", "sh", "txt", "toml"
    );

    private final GitHubClientService gitHubClientService;
    private final DependencyScannerService dependencyScannerService;
    private final SecretScannerService secretScannerService;
    private final ConfigScannerService configScannerService;
    private final RiskScoringService riskScoringService;
    private final SecurityScanRepository scanRepository;
    private final SecurityFindingRepository findingRepository;

    public SecurityScanResponse runScan(SecurityScanRequest request) {
        String repoUrl = request.resolveRepoUrl();
        GitHubTreeResult tree = gitHubClientService.fetchRepositoryTree(repoUrl, request.branch());

        List<RepositoryFileDto> candidates = selectSecurityFiles(tree.files());
        Map<String, String> fileContents = new LinkedHashMap<>();
        for (RepositoryFileDto file : candidates) {
            if (file.sha() == null) {
                continue;
            }
            gitHubClientService.getFileContent(tree.owner(), tree.repository(), file.sha(), MAX_SCAN_FILE_BYTES)
                    .ifPresent(content -> fileContents.put(file.path(), content));
        }

        List<DependencyFindingDTO> dependencies = dependencyScannerService.scanDependencies(fileContents);
        List<SecurityFindingDTO> secretFindings = secretScannerService.scanSecrets(fileContents);
        List<SecurityFindingDTO> configFindings = configScannerService.scanConfigurations(fileContents);

        List<SecurityFindingDTO> allFindings = new ArrayList<>();
        allFindings.addAll(secretFindings);
        allFindings.addAll(configFindings);
        for (DependencyFindingDTO dep : dependencies) {
            if ("VULNERABLE".equalsIgnoreCase(dep.status())) {
                allFindings.add(new SecurityFindingDTO(
                        UUID.randomUUID().toString(),
                        "DEPENDENCY",
                        dep.severity(),
                        "Vulnerable " + dep.ecosystem() + " Package: " + dep.packageName() + "@" + dep.version(),
                        dep.filePath(),
                        null,
                        dep.packageName() + " (" + dep.version() + ") matched advisory " + dep.advisoryId() + ".",
                        dep.recommendation(),
                        dep.advisoryId()
                ));
            }
        }

        List<SecurityFindingDTO> sortedFindings = riskScoringService.sortBySeverity(allFindings);
        SecuritySummaryDTO summary = riskScoringService.summarize(sortedFindings);
        int riskScore = riskScoringService.calculateRiskScore(summary);

        UUID scanId = UUID.randomUUID();
        OffsetDateTime now = OffsetDateTime.now();
        String fullRepoName = tree.owner() + "/" + tree.repository();

        SecurityScan scan = new SecurityScan(
                scanId,
                fullRepoName,
                repoUrl,
                tree.branch(),
                "COMPLETED",
                riskScore,
                summary.critical(),
                summary.high(),
                summary.medium(),
                summary.low(),
                sortedFindings.size(),
                now
        );
        scanRepository.save(scan);

        List<SecurityFinding> entities = toFindingEntities(scanId, sortedFindings, dependencies);
        findingRepository.saveAll(entities);

        return new SecurityScanResponse(
                scanId.toString(),
                fullRepoName,
                repoUrl,
                tree.branch(),
                "COMPLETED",
                riskScore,
                summary,
                sortedFindings.size(),
                now,
                sortedFindings,
                dependencies
        );
    }

    public SecurityScanResponse getScan(UUID scanId) {
        SecurityScan scan = scanRepository.findById(scanId)
                .orElseThrow(() -> new IllegalArgumentException("Security scan not found: " + scanId));
        List<SecurityFinding> rows = findingRepository.findByScanId(scanId);
        return toResponse(scan, rows);
    }

    public List<SecurityFindingDTO> getFindings(UUID scanId) {
        return getScan(scanId).findings();
    }

    public List<DependencyFindingDTO> getDependencies(UUID scanId) {
        return getScan(scanId).dependencies();
    }

    public List<SecurityScanResponse> getHistory() {
        return scanRepository.findRecent(20).stream()
                .map(scan -> new SecurityScanResponse(
                        scan.getId().toString(),
                        scan.getRepositoryName(),
                        scan.getRepositoryUrl(),
                        scan.getBranch(),
                        scan.getScanStatus(),
                        scan.getRiskScore(),
                        new SecuritySummaryDTO(
                                scan.getCriticalCount(),
                                scan.getHighCount(),
                                scan.getMediumCount(),
                                scan.getLowCount()
                        ),
                        scan.getTotalFindings(),
                        scan.getCreatedAt(),
                        List.of(),
                        List.of()
                ))
                .toList();
    }

    private List<RepositoryFileDto> selectSecurityFiles(List<RepositoryFileDto> files) {
        return files.stream()
                .filter(f -> "blob".equals(f.type()) && f.path() != null && f.size() > 0 && f.size() <= MAX_SCAN_FILE_BYTES)
                .filter(f -> !inExcludedDir(f.path()))
                .filter(this::isSecurityRelevant)
                .sorted(Comparator.comparingInt(this::priorityScore).reversed().thenComparing(RepositoryFileDto::path))
                .limit(MAX_SCANNED_FILES)
                .toList();
    }

    private boolean inExcludedDir(String path) {
        for (String segment : path.split("/")) {
            if (EXCLUDED_DIRS.contains(segment.toLowerCase(Locale.ROOT))) {
                return true;
            }
        }
        return false;
    }

    private boolean isSecurityRelevant(RepositoryFileDto file) {
        String lower = file.path().toLowerCase(Locale.ROOT);
        String name = lower.contains("/") ? lower.substring(lower.lastIndexOf('/') + 1) : lower;
        if (name.startsWith(".env") || name.equals(".gitignore")
                || name.equals("dockerfile") || name.startsWith("dockerfile.")
                || name.equals("package.json") || name.equals("package-lock.json")
                || name.equals("pom.xml") || name.equals("requirements.txt")) {
            return true;
        }
        int dotIdx = name.lastIndexOf('.');
        if (dotIdx < 0) {
            return false;
        }
        String ext = name.substring(dotIdx + 1);
        return SCANNABLE_EXTENSIONS.contains(ext);
    }

    private int priorityScore(RepositoryFileDto file) {
        String lower = file.path().toLowerCase(Locale.ROOT);
        String name = lower.contains("/") ? lower.substring(lower.lastIndexOf('/') + 1) : lower;
        if (name.equals("package-lock.json") || name.equals("package.json")
                || name.equals("pom.xml") || name.equals("requirements.txt")) {
            return 100;
        }
        if (name.startsWith(".env") || name.equals("dockerfile")
                || name.startsWith("docker-compose") || name.endsWith(".tf")
                || name.equals("application.properties") || name.equals(".gitignore")) {
            return 90;
        }
        return 10;
    }

    private List<SecurityFinding> toFindingEntities(
            UUID scanId,
            List<SecurityFindingDTO> findings,
            List<DependencyFindingDTO> dependencies
    ) {
        List<SecurityFinding> entities = new ArrayList<>();
        for (SecurityFindingDTO dto : findings) {
            entities.add(new SecurityFinding(
                    UUID.fromString(dto.id()),
                    scanId,
                    dto.category(),
                    dto.severity(),
                    dto.title(),
                    dto.filePath(),
                    dto.lineNumber(),
                    dto.description(),
                    dto.recommendation(),
                    null, null, null, null,
                    dto.advisoryId()
            ));
        }
        for (DependencyFindingDTO dep : dependencies) {
            entities.add(new SecurityFinding(
                    UUID.randomUUID(),
                    scanId,
                    "DEPENDENCY_INVENTORY",
                    dep.severity(),
                    dep.packageName() + "@" + dep.version(),
                    dep.filePath(),
                    null,
                    dep.recommendation(),
                    dep.recommendation(),
                    dep.packageName(),
                    dep.version(),
                    dep.ecosystem(),
                    dep.status(),
                    dep.advisoryId()
            ));
        }
        return entities;
    }

    private SecurityScanResponse toResponse(SecurityScan scan, List<SecurityFinding> rows) {
        List<SecurityFindingDTO> findings = new ArrayList<>();
        List<DependencyFindingDTO> dependencies = new ArrayList<>();

        for (SecurityFinding row : rows) {
            if ("DEPENDENCY_INVENTORY".equals(row.getCategory())) {
                dependencies.add(new DependencyFindingDTO(
                        row.getPackageName(),
                        row.getPackageVersion(),
                        row.getEcosystem(),
                        row.getSeverity(),
                        row.getVulnerabilityStatus(),
                        row.getAdvisoryId(),
                        row.getFilePath(),
                        row.getRecommendation()
                ));
            } else {
                findings.add(new SecurityFindingDTO(
                        row.getId().toString(),
                        row.getCategory(),
                        row.getSeverity(),
                        row.getTitle(),
                        row.getFilePath(),
                        row.getLineNumber(),
                        row.getDescription(),
                        row.getRecommendation(),
                        row.getAdvisoryId()
                ));
            }
        }

        return new SecurityScanResponse(
                scan.getId().toString(),
                scan.getRepositoryName(),
                scan.getRepositoryUrl(),
                scan.getBranch(),
                scan.getScanStatus(),
                scan.getRiskScore(),
                new SecuritySummaryDTO(
                        scan.getCriticalCount(),
                        scan.getHighCount(),
                        scan.getMediumCount(),
                        scan.getLowCount()
                ),
                scan.getTotalFindings(),
                scan.getCreatedAt(),
                riskScoringService.sortBySeverity(findings),
                dependencies
        );
    }
}
