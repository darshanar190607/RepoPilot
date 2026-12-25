package com.repomind.backend.service;

import com.repomind.backend.dto.SecurityFindingDTO;
import com.repomind.backend.scanner.SecretPatternScanner;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Scans repository files for accidentally committed secrets and credentials.
 */
@Service
@RequiredArgsConstructor
public class SecretScannerService {

    private final SecretPatternScanner secretPatternScanner;

    public List<SecurityFindingDTO> scanSecrets(Map<String, String> fileContents) {
        List<SecurityFindingDTO> findings = new ArrayList<>();
        for (Map.Entry<String, String> entry : fileContents.entrySet()) {
            findings.addAll(secretPatternScanner.scanFile(entry.getKey(), entry.getValue()));
        }
        return findings;
    }
}
