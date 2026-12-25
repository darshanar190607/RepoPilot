package com.repomind.backend.service;

import com.repomind.backend.dto.DependencyFindingDTO;
import com.repomind.backend.scanner.MavenScanner;
import com.repomind.backend.scanner.NpmScanner;
import com.repomind.backend.scanner.ParsedDependency;
import com.repomind.backend.scanner.PythonScanner;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Orchestrates dependency extraction across npm, Maven, and Python manifests/lockfiles
 * and queries {@link VulnerabilityService} for known advisories.
 */
@Service
@RequiredArgsConstructor
public class DependencyScannerService {

    private final NpmScanner npmScanner;
    private final MavenScanner mavenScanner;
    private final PythonScanner pythonScanner;
    private final VulnerabilityService vulnerabilityService;

    public List<DependencyFindingDTO> scanDependencies(Map<String, String> fileContents) {
        List<ParsedDependency> extracted = new ArrayList<>();
        Set<String> directoriesWithLockfile = new HashSet<>();

        // Pass 1: Prefer lockfiles for exact resolved dependency versions
        for (Map.Entry<String, String> entry : fileContents.entrySet()) {
            String path = entry.getKey();
            String fileName = fileNameOf(path).toLowerCase(Locale.ROOT);
            if (fileName.equals("package-lock.json")) {
                directoriesWithLockfile.add(parentDirOf(path));
                extracted.addAll(npmScanner.parsePackageLock(path, entry.getValue()));
            }
        }

        // Pass 2: Parse package.json (where lockfile wasn't present), pom.xml, requirements.txt
        for (Map.Entry<String, String> entry : fileContents.entrySet()) {
            String path = entry.getKey();
            String fileName = fileNameOf(path).toLowerCase(Locale.ROOT);
            if (fileName.equals("package.json") && !directoriesWithLockfile.contains(parentDirOf(path))) {
                extracted.addAll(npmScanner.parsePackageJson(path, entry.getValue()));
            } else if (fileName.equals("pom.xml")) {
                extracted.addAll(mavenScanner.parsePomXml(path, entry.getValue()));
            } else if (fileName.equals("requirements.txt")) {
                extracted.addAll(pythonScanner.parseRequirementsTxt(path, entry.getValue()));
            }
        }

        return vulnerabilityService.checkVulnerabilities(extracted);
    }

    private String fileNameOf(String path) {
        int idx = path.lastIndexOf('/');
        return idx >= 0 ? path.substring(idx + 1) : path;
    }

    private String parentDirOf(String path) {
        int idx = path.lastIndexOf('/');
        return idx >= 0 ? path.substring(0, idx) : "";
    }
}
