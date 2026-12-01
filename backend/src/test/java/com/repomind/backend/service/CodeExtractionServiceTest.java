package com.repomind.backend.service;

import com.repomind.backend.dto.GitHubBlobResponse;
import com.repomind.backend.dto.RepositoryFileDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CodeExtractionServiceTest {

    @Mock
    private GitHubClientService githubClientService;

    @Test
    void decodesBase64BlobIntoSourceCode() {
        CodeExtractionService service = new CodeExtractionService(githubClientService);
        String javaSource = "class HelloWorld {}";
        String base64 = Base64.getEncoder().encodeToString(javaSource.getBytes(StandardCharsets.UTF_8));
        RepositoryFileDto file = new RepositoryFileDto("HelloWorld.java", "blob", 19, "sha-1", "url");

        when(githubClientService.fetchBlob("octocat", "hello", "sha-1"))
                .thenReturn(new GitHubBlobResponse("sha-1", "node-1", 19, "url", base64, "base64"));

        String extracted = service.extractCode("octocat", "hello", file);

        assertEquals(javaSource, extracted);
    }

    @Test
    void throwsOnUnsupportedEncoding() {
        CodeExtractionService service = new CodeExtractionService(githubClientService);
        RepositoryFileDto file = new RepositoryFileDto("HelloWorld.java", "blob", 19, "sha-1", "url");

        when(githubClientService.fetchBlob("octocat", "hello", "sha-1"))
                .thenReturn(new GitHubBlobResponse("sha-1", "node-1", 19, "url", "raw", "utf-8"));

        assertThrows(IllegalArgumentException.class, () -> service.extractCode("octocat", "hello", file));
    }
}
