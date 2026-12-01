package com.repomind.backend.service;

import com.repomind.backend.dto.GitHubBlobResponse;
import com.repomind.backend.exception.GitHubApiException;
import com.repomind.backend.service.GitHubClientService.GitHubTreeResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class GitHubClientServiceTest {

    private MockRestServiceServer server;
    private GitHubClientService gitHubClientService;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl("https://api.github.com");
        server = MockRestServiceServer.bindTo(builder).build();
        gitHubClientService = new GitHubClientService(builder.build());
    }

    @Test
    void fetchesMetadataDefaultBranchTreeShaAndRecursiveTree() {
        server.expect(requestTo("https://api.github.com/repos/octocat/hello-world"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {
                          "name": "hello-world",
                          "full_name": "octocat/hello-world",
                          "default_branch": "main",
                          "private": false
                        }
                        """, MediaType.APPLICATION_JSON));

        server.expect(requestTo("https://api.github.com/repos/octocat/hello-world/branches/main"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {
                          "commit": {
                            "sha": "commit-sha-123",
                            "commit": {
                              "tree": {
                                "sha": "tree-sha-456"
                              }
                            }
                          }
                        }
                        """, MediaType.APPLICATION_JSON));

        server.expect(requestTo("https://api.github.com/repos/octocat/hello-world/git/trees/tree-sha-456?recursive=1"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {
                          "truncated": false,
                          "tree": [
                            {
                              "path": "README.md",
                              "type": "blob",
                              "size": 120,
                              "sha": "blob-sha-1",
                              "url": "https://api.github.com/repos/octocat/hello-world/git/blobs/blob-sha-1"
                            }
                          ]
                        }
                        """, MediaType.APPLICATION_JSON));

        GitHubTreeResult result = gitHubClientService.fetchRepositoryTree("https://github.com/octocat/hello-world.git", null);

        assertEquals("octocat", result.owner());
        assertEquals("hello-world", result.repository());
        assertEquals("main", result.branch());
        assertFalse(result.truncated());
        assertEquals(1, result.files().size());
        assertEquals("README.md", result.files().getFirst().path());
        server.verify();
    }

    @Test
    void throwsGitHubApiExceptionOnNotFound() {
        server.expect(requestTo("https://api.github.com/repos/octocat/missing"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        GitHubApiException ex = assertThrows(
                GitHubApiException.class,
                () -> gitHubClientService.fetchRepositoryTree("https://github.com/octocat/missing", null)
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
        assertTrue(ex.getMessage().contains("not found"));
        server.verify();
    }

    @Test
    void throwsRateLimitMessageWhenQuotaExhausted() {
        HttpHeaders headers = new HttpHeaders();
        headers.add("X-RateLimit-Remaining", "0");

        server.expect(requestTo("https://api.github.com/repos/octocat/hello-world"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.FORBIDDEN).headers(headers));

        GitHubApiException ex = assertThrows(
                GitHubApiException.class,
                () -> gitHubClientService.fetchRepositoryTree("https://github.com/octocat/hello-world", null)
        );

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
        assertTrue(ex.getMessage().contains("rate limit"));
        server.verify();
    }

    @Test
    void decodesBase64BlobContent() {
        String rawText = "<project><name>spring-petclinic</name></project>";
        String encodedWithNewline = Base64.getEncoder().encodeToString(rawText.getBytes(StandardCharsets.UTF_8));
        String chunked = encodedWithNewline.substring(0, 12) + "\n" + encodedWithNewline.substring(12);

        server.expect(requestTo("https://api.github.com/repos/spring-projects/spring-petclinic/git/blobs/blob-sha-1"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {
                          "sha": "blob-sha-1",
                          "size": %d,
                          "encoding": "base64",
                          "content": "%s"
                        }
                        """.formatted(rawText.length(), chunked.replace("\n", "\\n")), MediaType.APPLICATION_JSON));

        Optional<String> content = gitHubClientService.getFileContent(
                "spring-projects", "spring-petclinic", "blob-sha-1", 1024
        );

        assertTrue(content.isPresent());
        assertEquals(rawText, content.get());
        server.verify();
    }

    @Test
    void skipsBlobExceedingMaxFileSize() {
        server.expect(requestTo("https://api.github.com/repos/spring-projects/spring-petclinic/git/blobs/blob-sha-big"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {
                          "sha": "blob-sha-big",
                          "size": 500000,
                          "encoding": "base64",
                          "content": "SGVsbG8="
                        }
                        """, MediaType.APPLICATION_JSON));

        Optional<String> oversized = gitHubClientService.getFileContent(
                "spring-projects", "spring-petclinic", "blob-sha-big", 1024
        );

        assertTrue(oversized.isEmpty());
        server.verify();
    }

    @Test
    void fetchesRawGitHubBlobResponse() {
        server.expect(requestTo("https://api.github.com/repos/octocat/hello-world/git/blobs/sha-xyz"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {
                          "sha": "sha-xyz",
                          "node_id": "MDQ6QmxvYjE=",
                          "size": 12,
                          "url": "https://api.github.com/repos/octocat/hello-world/git/blobs/sha-xyz",
                          "content": "SGVsbG8gd29ybGQ=",
                          "encoding": "base64"
                        }
                        """, MediaType.APPLICATION_JSON));

        GitHubBlobResponse blob = gitHubClientService.fetchBlob("octocat", "hello-world", "sha-xyz");

        assertEquals("sha-xyz", blob.sha());
        assertEquals("MDQ6QmxvYjE=", blob.node_id());
        assertEquals(12, blob.size());
        assertEquals("base64", blob.encoding());
        assertEquals("SGVsbG8gd29ybGQ=", blob.content());
        server.verify();
    }
}
