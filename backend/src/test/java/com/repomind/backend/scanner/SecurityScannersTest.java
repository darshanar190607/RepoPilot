package com.repomind.backend.scanner;

import com.repomind.backend.dto.SecurityFindingDTO;
import com.repomind.backend.dto.SecuritySummaryDTO;
import com.repomind.backend.service.RiskScoringService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SecurityScannersTest {

    private final NpmScanner npmScanner = new NpmScanner();
    private final MavenScanner mavenScanner = new MavenScanner();
    private final PythonScanner pythonScanner = new PythonScanner();
    private final SecretPatternScanner secretScanner = new SecretPatternScanner();
    private final DockerConfigScanner configScanner = new DockerConfigScanner();
    private final RiskScoringService riskScoringService = new RiskScoringService(50);

    @Test
    void npmScannerPrefersLockfileAndNormalizesPackageJson() {
        String lockJson = """
                {
                  "lockfileVersion": 3,
                  "packages": {
                    "": { "name": "demo" },
                    "node_modules/axios": { "version": "0.21.1" }
                  }
                }
                """;
        List<ParsedDependency> lockDeps = npmScanner.parsePackageLock("package-lock.json", lockJson);
        assertEquals(1, lockDeps.size());
        assertEquals("axios", lockDeps.get(0).name());
        assertEquals("0.21.1", lockDeps.get(0).version());

        String pkgJson = """
                { "dependencies": { "express": "^4.17.1", "local-pkg": "workspace:*" } }
                """;
        List<ParsedDependency> pkgDeps = npmScanner.parsePackageJson("package.json", pkgJson);
        assertEquals(1, pkgDeps.size());
        assertEquals("4.17.1", pkgDeps.get(0).version());
    }

    @Test
    void mavenScannerResolvesPropertiesAndIgnoresMalformedXml() {
        String pom = """
                <project>
                  <properties>
                    <jackson.version>2.15.2</jackson.version>
                  </properties>
                  <dependencies>
                    <dependency>
                      <groupId>com.fasterxml.jackson.core</groupId>
                      <artifactId>jackson-databind</artifactId>
                      <version>${jackson.version}</version>
                    </dependency>
                  </dependencies>
                </project>
                """;
        List<ParsedDependency> deps = mavenScanner.parsePomXml("pom.xml", pom);
        assertEquals(1, deps.size());
        assertEquals("com.fasterxml.jackson.core:jackson-databind", deps.get(0).name());
        assertEquals("2.15.2", deps.get(0).version());

        assertTrue(mavenScanner.parsePomXml("pom.xml", "<broken").isEmpty());
    }

    @Test
    void pythonScannerParsesRequirementsTxt() {
        String reqs = """
                # comment
                requests==2.31.0
                flask>=2.3.2
                """;
        List<ParsedDependency> deps = pythonScanner.parseRequirementsTxt("requirements.txt", reqs);
        assertEquals(2, deps.size());
        assertEquals("PyPI", deps.get(0).ecosystem());
    }

    @Test
    void secretScannerDetectsAndMasksCredentialsWithoutExposingRawSecret() {
        String fakeAws = "AKIA" + "IOSFODNN7EXAMPLE";
        String fakeGh = "ghp_" + "1234567890abcdefghij123456";
        String envContent = "AWS_ACCESS_KEY_ID=" + fakeAws + "\nGITHUB_TOKEN=" + fakeGh + "\nSAFE_VAR=${ENV_VAR}\n";

        List<SecurityFindingDTO> findings = secretScanner.scanFile("backend/.env", envContent);
        assertEquals(2, findings.size());
        for (SecurityFindingDTO f : findings) {
            assertEquals("CRITICAL", f.severity());
            assertFalse(f.description().contains(fakeAws));
            assertFalse(f.description().contains(fakeGh));
        }
        assertTrue(secretScanner.scanFile(".env.example", envContent).isEmpty());
    }

    @Test
    void configScannerFlagsDockerfileRootAndComposePrivileged() {
        String dockerfile = "FROM node:22-alpine\nWORKDIR /app\nCOPY . .\nCMD [\"npm\", \"start\"]\n";
        List<SecurityFindingDTO> dockerFindings = configScanner.scanFile("Dockerfile", dockerfile);
        assertTrue(dockerFindings.stream().anyMatch(f -> f.title().contains("Non-Root USER")));

        String compose = "services:\n  app:\n    privileged: true\n";
        List<SecurityFindingDTO> composeFindings = configScanner.scanFile("docker-compose.yml", compose);
        assertTrue(composeFindings.stream().anyMatch(f -> "HIGH".equals(f.severity())));
    }

    @Test
    void riskScoringServiceComputesWeightedScoreAndCap() {
        SecuritySummaryDTO summary = new SecuritySummaryDTO(2, 3, 2, 1); // 20+21+8+1 = 50
        assertEquals(100, riskScoringService.calculateRiskScore(summary));
    }
}
