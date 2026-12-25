package com.repomind.backend.testing.controller;

import com.repomind.backend.testing.dto.AIFailureExplanationDTO;
import com.repomind.backend.testing.dto.FrameworkDetectionResponse;
import com.repomind.backend.testing.dto.TestDetectionRequest;
import com.repomind.backend.testing.dto.TestPerformanceDTO;
import com.repomind.backend.testing.dto.TestingRunResponse;
import com.repomind.backend.testing.service.TestingOrchestrationService;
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
 * REST API endpoints for automated framework detection, isolated Docker test execution,
 * performance intelligence, and AI failure explanations.
 */
@RestController
@RequestMapping("/api/v1/testing")
@RequiredArgsConstructor
public class TestingController {

    private final TestingOrchestrationService testingService;

    @GetMapping("/frameworks")
    public ResponseEntity<List<String>> getFrameworks() {
        return ResponseEntity.ok(testingService.getSupportedFrameworks());
    }

    @PostMapping("/detect")
    public ResponseEntity<FrameworkDetectionResponse> detect(@RequestBody TestDetectionRequest request) {
        return ResponseEntity.ok(testingService.detectFramework(request));
    }

    @PostMapping("/run")
    public ResponseEntity<TestingRunResponse> runTests(@RequestBody TestDetectionRequest request) {
        return ResponseEntity.ok(testingService.runTests(request));
    }

    @GetMapping("/runs")
    public ResponseEntity<List<TestingRunResponse>> getRuns() {
        return ResponseEntity.ok(testingService.getRuns());
    }

    @GetMapping("/runs/{id}")
    public ResponseEntity<TestingRunResponse> getRun(@PathVariable UUID id) {
        return ResponseEntity.ok(testingService.getRun(id));
    }

    @GetMapping("/runs/{id}/performance")
    public ResponseEntity<TestPerformanceDTO> getPerformance(@PathVariable UUID id) {
        return ResponseEntity.ok(testingService.getPerformance(id));
    }

    @GetMapping("/runs/{id}/explanation")
    public ResponseEntity<AIFailureExplanationDTO> getExplanation(@PathVariable UUID id) {
        return ResponseEntity.ok(testingService.getExplanation(id));
    }
}
