package com.repomind.backend.service;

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
}
