package com.repomind.backend.service;

import com.repomind.backend.dto.SecurityFindingDTO;
import com.repomind.backend.scanner.DockerConfigScanner;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Scans DevOps and application configuration files for security misconfigurations.
 */
@Service
@RequiredArgsConstructor
public class ConfigScannerService {

    private final DockerConfigScanner dockerConfigScanner;

    public List<SecurityFindingDTO> scanConfigurations(Map<String, String> fileContents) {
        List<SecurityFindingDTO> findings = new ArrayList<>();
        for (Map.Entry<String, String> entry : fileContents.entrySet()) {
            findings.addAll(dockerConfigScanner.scanFile(entry.getKey(), entry.getValue()));
        }
        return findings;
    }
}
