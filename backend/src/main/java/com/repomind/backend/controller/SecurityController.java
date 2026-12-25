package com.repomind.backend.controller;

import com.repomind.backend.dto.DependencyFindingDTO;
import com.repomind.backend.dto.SecurityFindingDTO;
import com.repomind.backend.dto.SecurityScanRequest;
import com.repomind.backend.dto.SecurityScanResponse;
import com.repomind.backend.service.SecurityAnalysisService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * REST endpoints for static security scanning (dependencies, secrets, and config checks).
 */
@RestController
@RequestMapping({"/api/v1/security", "/api/security"})
@RequiredArgsConstructor
public class SecurityController {

    private final SecurityAnalysisService securityAnalysisService;

    @PostMapping("/scan")
    public ResponseEntity<SecurityScanResponse> startScan(@RequestBody SecurityScanRequest request) {
        return ResponseEntity.ok(securityAnalysisService.runScan(request));
    }

    @GetMapping("/scan/{id}")
    public ResponseEntity<SecurityScanResponse> getScan(@PathVariable UUID id) {
        return ResponseEntity.ok(securityAnalysisService.getScan(id));
    }

    @GetMapping("/scan/{id}/findings")
    public ResponseEntity<List<SecurityFindingDTO>> getFindings(@PathVariable UUID id) {
        return ResponseEntity.ok(securityAnalysisService.getFindings(id));
    }

    @GetMapping("/scan/{id}/dependencies")
    public ResponseEntity<List<DependencyFindingDTO>> getDependencies(@PathVariable UUID id) {
        return ResponseEntity.ok(securityAnalysisService.getDependencies(id));
    }

    @GetMapping("/history")
    public ResponseEntity<List<SecurityScanResponse>> getHistory() {
        return ResponseEntity.ok(securityAnalysisService.getHistory());
    }
}
