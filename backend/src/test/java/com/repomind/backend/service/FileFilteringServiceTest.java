package com.repomind.backend.service;

import com.repomind.backend.dto.RepositoryFileDto;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileFilteringServiceTest {

    private final FileFilteringService filteringService = new FileFilteringService();

    @Test
    void excludesIgnoredDirectoriesExtensionsBinariesAndOversizedFilesEvenInsideSrc() {
        List<RepositoryFileDto> input = List.of(
                new RepositoryFileDto("src/main/java/com/app/UserController.java", "blob", 1200, "sha1", "url1"),
                new RepositoryFileDto("src/main/java", "tree", 0, "sha2", "url2"),
                new RepositoryFileDto("node_modules/pkg/index.js", "blob", 500, "sha3", "url3"),
                new RepositoryFileDto(".git/HEAD", "blob", 50, "sha4", "url4"),
                new RepositoryFileDto("target/classes/App.class", "blob", 800, "sha5", "url5"),
                new RepositoryFileDto("build/app.jar", "blob", 10_000, "sha6", "url6"),
                new RepositoryFileDto("dist/bundle.js", "blob", 1000, "sha7", "url7"),
                new RepositoryFileDto(".next/server/app.js", "blob", 1000, "sha8", "url8"),
                new RepositoryFileDto("coverage/lcov.info", "blob", 1000, "sha9", "url9"),
                new RepositoryFileDto("vendor/lib.php", "blob", 1000, "sha10", "url10"),
                new RepositoryFileDto("__pycache__/main.pyc", "blob", 1000, "sha11", "url11"),
                new RepositoryFileDto("src/assets/logo.png", "blob", 5000, "sha12", "url12"),
                new RepositoryFileDto("src/data/huge.json", "blob", 300_000, "sha13", "url13"),
                new RepositoryFileDto("src/data/records.csv", "blob", 2000, "sha14", "url14"),
                new RepositoryFileDto("package-lock.json", "blob", 2000, "sha15", "url15"),
                new RepositoryFileDto("yarn.lock", "blob", 2000, "sha16", "url16"),
                new RepositoryFileDto("docs/manual.pdf", "blob", 2000, "sha17", "url17"),
                new RepositoryFileDto("bin/tool.exe", "blob", 2000, "sha18", "url18")
        );

        List<RepositoryFileDto> result = filteringService.filterFiles(input);

        assertEquals(1, result.size());
        assertEquals("src/main/java/com/app/UserController.java", result.getFirst().path());
    }

    @Test
    void retainsAndPrioritizesHighPriorityAndArchitecturalFiles() {
        List<RepositoryFileDto> input = List.of(
                new RepositoryFileDto("src/utils/StringHelper.java", "blob", 400, "s1", "u1"),
                new RepositoryFileDto("src/components/Navbar.tsx", "blob", 800, "s2", "u2"),
                new RepositoryFileDto("src/main/java/com/app/service/UserService.java", "blob", 1200, "s3", "u3"),
                new RepositoryFileDto(".github/workflows/ci.yml", "blob", 600, "s4", "u4"),
                new RepositoryFileDto("README.md", "blob", 500, "s5", "u5"),
                new RepositoryFileDto("pom.xml", "blob", 1500, "s6", "u6"),
                new RepositoryFileDto("Dockerfile", "blob", 300, "s7", "u7"),
                new RepositoryFileDto("infra/main.tf", "blob", 700, "s8", "u8")
        );

        List<RepositoryFileDto> result = filteringService.filterFiles(input);

        assertEquals(8, result.size());
        List<String> paths = result.stream().map(RepositoryFileDto::path).toList();
        assertTrue(paths.indexOf("README.md") < paths.indexOf(".github/workflows/ci.yml"));
        assertTrue(paths.indexOf(".github/workflows/ci.yml") < paths.indexOf("src/main/java/com/app/service/UserService.java"));
        assertTrue(paths.indexOf("src/main/java/com/app/service/UserService.java") < paths.indexOf("src/components/Navbar.tsx"));
        assertTrue(paths.indexOf("src/components/Navbar.tsx") < paths.indexOf("src/utils/StringHelper.java"));
    }

    @Test
    void capsRetainedFilesAtMaxLimitForLargeRepositories() {
        List<RepositoryFileDto> hugeRepo = IntStream.range(0, 800)
                .mapToObj(i -> new RepositoryFileDto("src/file_" + i + ".java", "blob", 100, "sha" + i, "url" + i))
                .toList();

        List<RepositoryFileDto> result = filteringService.filterFiles(hugeRepo);

        assertEquals(FileFilteringService.MAX_RETAINED_FILES, result.size());
        assertFalse(result.isEmpty());
    }

    @Test
    void excludesRealEnvSecretsWhileRetainingSpecialFiles() {
        List<RepositoryFileDto> input = List.of(
                new RepositoryFileDto(".env", "blob", 120, "s1", "u1"),
                new RepositoryFileDto(".env.local", "blob", 120, "s2", "u2"),
                new RepositoryFileDto("certs/private.pem", "blob", 120, "s8", "u8"),
                new RepositoryFileDto("certs/server.key", "blob", 120, "s9", "u9"),
                new RepositoryFileDto("config/app-secret.yml", "blob", 120, "s10", "u10"),
                new RepositoryFileDto("config/credentials.json", "blob", 120, "s11", "u11"),
                new RepositoryFileDto(".env.example", "blob", 120, "s3", "u3"),
                new RepositoryFileDto("Dockerfile", "blob", 200, "s4", "u4"),
                new RepositoryFileDto("Makefile", "blob", 200, "s5", "u5"),
                new RepositoryFileDto(".gitignore", "blob", 100, "s6", "u6"),
                new RepositoryFileDto("empty.java", "blob", 0, "s7", "u7")
        );

        List<String> paths = filteringService.filterFiles(input).stream()
                .map(RepositoryFileDto::path)
                .toList();

        assertEquals(List.of("Dockerfile", ".env.example", ".gitignore", "Makefile"), paths);
    }
}
