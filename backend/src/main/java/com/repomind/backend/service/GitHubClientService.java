package com.repomind.backend.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.repomind.backend.dto.GitHubBlobResponse;
import com.repomind.backend.dto.RepositoryFileDto;
import com.repomind.backend.exception.GitHubApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Communicates with the GitHub REST API using {@link RestClient} to fetch
 * repository metadata, resolve the target branch's tree SHA, and retrieve the recursive file tree.
 */
@Service
public class GitHubClientService {

    private static final Logger log = LoggerFactory.getLogger(GitHubClientService.class);

    private final RestClient githubRestClient;

    public GitHubClientService(RestClient githubRestClient) {
        this.githubRestClient = githubRestClient;
    }

    /**
     * Fetches the recursive file tree for the given GitHub repository URL and optional branch.
     */
    public GitHubTreeResult fetchRepositoryTree(String repositoryUrl, String requestedBranch) {
        RepoCoordinates coords = parseRepositoryUrl(repositoryUrl);

        // 1. Get repository metadata
        GitHubRepoMetadata metadata = getRepositoryMetadata(coords.owner(), coords.repo());

        // 2. Identify the default branch (unless a branch was explicitly requested)
        String branch = StringUtils.hasText(requestedBranch)
                ? requestedBranch.trim()
                : metadata.defaultBranch();
        if (!StringUtils.hasText(branch)) {
            throw new GitHubApiException(
                    HttpStatus.BAD_GATEWAY,
                    "Unable to determine default branch for " + coords.owner() + "/" + coords.repo()
            );
        }

        // 3. Retrieve the branch's latest commit / tree SHA
        String treeSha = getBranchTreeSha(coords.owner(), coords.repo(), branch);

        // 4. Call the recursive Git Trees API
        GitHubTreeResponse treeResponse = getRecursiveTree(coords.owner(), coords.repo(), treeSha);
        if (treeResponse.truncated()) {
            log.warn("GitHub recursive tree response was truncated for {}/{} on branch {}",
                    coords.owner(), coords.repo(), branch);
        }

        List<RepositoryFileDto> files = treeResponse.tree().stream()
                .map(item -> new RepositoryFileDto(
                        item.path(),
                        item.type(),
                        item.size() != null ? item.size() : 0L,
                        item.sha(),
                        item.url()
                ))
                .toList();

        return new GitHubTreeResult(coords.owner(), coords.repo(), branch, treeResponse.truncated(), files);
    }

    public GitHubRepoMetadata getRepositoryMetadata(String owner, String repo) {
        GitHubRepoMetadata metadata = executeGitHubCall(
                () -> githubRestClient.get()
                        .uri("/repos/{owner}/{repo}", owner, repo)
                        .retrieve()
                        .body(GitHubRepoMetadata.class),
                "repository " + owner + "/" + repo
        );

        if (metadata == null) {
            throw new GitHubApiException(HttpStatus.BAD_GATEWAY, "GitHub API returned empty repository metadata");
        }
        return metadata;
    }

    public String getBranchTreeSha(String owner, String repo, String branch) {
        GitHubBranchResponse branchResponse = executeGitHubCall(
                () -> githubRestClient.get()
                        .uri("/repos/{owner}/{repo}/branches/{branch}", owner, repo, branch)
                        .retrieve()
                        .body(GitHubBranchResponse.class),
                "branch '" + branch + "' of " + owner + "/" + repo
        );

        if (branchResponse == null || branchResponse.commit() == null) {
            throw new GitHubApiException(HttpStatus.BAD_GATEWAY, "GitHub API returned empty branch metadata");
        }

        // Prefer the explicit tree SHA if present; fall back to commit SHA (both are accepted by /git/trees/{sha})
        if (branchResponse.commit().commit() != null
                && branchResponse.commit().commit().tree() != null
                && StringUtils.hasText(branchResponse.commit().commit().tree().sha())) {
            return branchResponse.commit().commit().tree().sha();
        }
        if (StringUtils.hasText(branchResponse.commit().sha())) {
            return branchResponse.commit().sha();
        }

        throw new GitHubApiException(
                HttpStatus.BAD_GATEWAY,
                "Unable to resolve commit or tree SHA for branch '" + branch + "'"
        );
    }

    private GitHubTreeResponse getRecursiveTree(String owner, String repo, String treeSha) {
        GitHubTreeResponse response = executeGitHubCall(
                () -> githubRestClient.get()
                        .uri("/repos/{owner}/{repo}/git/trees/{treeSha}?recursive=1", owner, repo, treeSha)
                        .retrieve()
                        .body(GitHubTreeResponse.class),
                "git tree " + treeSha + " of " + owner + "/" + repo
        );

        if (response == null || response.tree() == null) {
            throw new GitHubApiException(HttpStatus.BAD_GATEWAY, "GitHub API returned an empty tree response");
        }
        return response;
    }

    /**
     * Fetches a raw blob payload from the GitHub Git Blobs API using the injected {@link RestClient}.
     */
    public GitHubBlobResponse fetchBlob(String owner, String repository, String sha) {
        return executeGitHubCall(
                () -> githubRestClient.get()
                        .uri("/repos/{owner}/{repo}/git/blobs/{sha}", owner, repository, sha)
                        .retrieve()
                        .body(GitHubBlobResponse.class),
                "blob " + sha + " of " + owner + "/" + repository
        );
    }

    /**
     * Retrieves a blob from the GitHub Git Blobs API, enforces {@code maxFileSizeBytes},
     * and decodes Base64 content into UTF-8 text.
     */
    public Optional<String> getFileContent(String owner, String repo, String fileSha, long maxFileSizeBytes) {
        GitHubBlobResponse blob = fetchBlob(owner, repo, fileSha);

        if (blob == null || blob.content() == null) {
            return Optional.empty();
        }
        if (blob.size() != null && blob.size() > maxFileSizeBytes) {
            return Optional.empty();
        }

        if ("base64".equalsIgnoreCase(blob.encoding())) {
            byte[] decoded = Base64.getMimeDecoder().decode(blob.content());
            if (decoded.length > maxFileSizeBytes) {
                return Optional.empty();
            }
            return Optional.of(new String(decoded, StandardCharsets.UTF_8));
        }

        if (blob.content().getBytes(StandardCharsets.UTF_8).length > maxFileSizeBytes) {
            return Optional.empty();
        }
        return Optional.of(blob.content());
    }

    /**
     * Fetches a single file from the GitHub Contents API for the given owner, repo, path, and optional branch.
     */
    public GitHubContentResponse fetchContent(String owner, String repo, String path, String branch) {
        return executeGitHubCall(
                () -> {
                    if (StringUtils.hasText(branch)) {
                        return githubRestClient.get()
                                .uri("/repos/{owner}/{repo}/contents/{path}?ref={branch}", owner, repo, path, branch)
                                .retrieve()
                                .body(GitHubContentResponse.class);
                    }
                    return githubRestClient.get()
                            .uri("/repos/{owner}/{repo}/contents/{path}", owner, repo, path)
                            .retrieve()
                            .body(GitHubContentResponse.class);
                },
                "file '" + path + "' of " + owner + "/" + repo
        );
    }

    public record GitHubContentResponse(
            String name,
            String path,
            String type,
            Long size,
            String encoding,
            String content
    ) {
    }

    // 5. Centralized GitHub API error handling
    private <T> T executeGitHubCall(Supplier<T> call, String targetDescription) {
        try {
            return call.get();
        } catch (RestClientResponseException ex) {
            throw mapHttpError(ex, targetDescription);
        } catch (RestClientException ex) {
            throw new GitHubApiException(
                    HttpStatus.BAD_GATEWAY,
                    "Failed to communicate with GitHub API while fetching " + targetDescription,
                    ex
            );
        }
    }

    private GitHubApiException mapHttpError(RestClientResponseException ex, String targetDescription) {
        HttpStatusCode status = ex.getStatusCode();
        int code = status.value();

        if (code == HttpStatus.NOT_FOUND.value()) {
            return new GitHubApiException(status, "GitHub resource not found: " + targetDescription, ex);
        }
        if (code == HttpStatus.UNAUTHORIZED.value()) {
            return new GitHubApiException(status, "GitHub API authentication failed (check GITHUB_TOKEN)", ex);
        }
        if (code == HttpStatus.FORBIDDEN.value() || code == HttpStatus.TOO_MANY_REQUESTS.value()) {
            String remaining = ex.getResponseHeaders() != null
                    ? ex.getResponseHeaders().getFirst("X-RateLimit-Remaining")
                    : null;
            String message = "0".equals(remaining)
                    ? "GitHub API rate limit exceeded. Configure GITHUB_TOKEN for higher rate limits."
                    : "GitHub API access forbidden for " + targetDescription;
            return new GitHubApiException(status, message, ex);
        }
        if (code == HttpStatus.CONFLICT.value()) {
            return new GitHubApiException(status, "GitHub repository is empty: " + targetDescription, ex);
        }
        return new GitHubApiException(
                status,
                "GitHub API error (" + code + ") while fetching " + targetDescription,
                ex
        );
    }

    RepoCoordinates parseRepositoryUrl(String repositoryUrl) {
        URI uri = URI.create(repositoryUrl.trim());
        String path = uri.getPath();
        if (!StringUtils.hasText(path)) {
            throw new IllegalArgumentException("Invalid GitHub repository URL: " + repositoryUrl);
        }

        String cleaned = path.replaceAll("^/+|/+$", "");
        if (cleaned.endsWith(".git")) {
            cleaned = cleaned.substring(0, cleaned.length() - 4);
        }

        String[] segments = cleaned.split("/");
        if (segments.length != 2 || !StringUtils.hasText(segments[0]) || !StringUtils.hasText(segments[1])) {
            throw new IllegalArgumentException("GitHub URL must follow https://github.com/{owner}/{repo}");
        }

        return new RepoCoordinates(segments[0], segments[1]);
    }

    public record RepoCoordinates(String owner, String repo) {
    }

    public record GitHubRepoMetadata(
            String name,
            @JsonProperty("full_name") String fullName,
            @JsonProperty("default_branch") String defaultBranch,
            @JsonProperty("private") boolean isPrivate
    ) {
    }

    public record GitHubTreeResult(
            String owner,
            String repository,
            String branch,
            boolean truncated,
            List<RepositoryFileDto> files
    ) {
    }

    private record GitHubBranchResponse(BranchCommit commit) {
    }

    private record BranchCommit(String sha, CommitDetails commit) {
    }

    private record CommitDetails(TreeRef tree) {
    }

    private record TreeRef(String sha) {
    }

    private record GitHubTreeResponse(boolean truncated, List<GitHubTreeItem> tree) {
    }

    private record GitHubTreeItem(String path, String type, Long size, String sha, String url) {
    }
}
