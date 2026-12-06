package com.repomind.backend.service;

import com.repomind.backend.dto.RepositoryFileDto;
import com.repomind.backend.dto.RepositoryFileResponse;
import com.repomind.backend.dto.RepositoryTreeNodeDTO;
import com.repomind.backend.exception.GitHubApiException;
import com.repomind.backend.service.GitHubClientService.GitHubContentResponse;
import com.repomind.backend.service.GitHubClientService.GitHubTreeResult;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Set;

/**
 * Explores GitHub repository trees and file contents using {@link GitHubClientService}.
 */
@Service
@RequiredArgsConstructor
public class RepositoryExplorerService {

    private static final long MAX_FILE_SIZE_BYTES = 512 * 1024; // 512 KB
    private static final Set<String> BINARY_EXTENSIONS = Set.of(
            ".png", ".jpg", ".jpeg", ".gif", ".webp", ".ico", ".bmp",
            ".pdf", ".zip", ".tar", ".gz", ".7z", ".rar",
            ".jar", ".war", ".class", ".exe", ".dll", ".so", ".dylib",
            ".woff", ".woff2", ".ttf", ".eot", ".mp3", ".mp4", ".mov", ".avi"
    );

    private final GitHubClientService gitHubClientService;

    public List<RepositoryTreeNodeDTO> getRepositoryTree(String owner, String repo, String branch) {
        validateCoordinates(owner, repo);
        String repoUrl = "https://github.com/" + owner.trim() + "/" + repo.trim();
        GitHubTreeResult result = gitHubClientService.fetchRepositoryTree(repoUrl, branch);

        return result.files().stream()
                .filter(file -> !"blob".equalsIgnoreCase(file.type()) || !isBinaryFile(file.path()))
                .filter(file -> file.size() <= MAX_FILE_SIZE_BYTES)
                .map(this::toTreeNode)
                .toList();
    }

    public RepositoryFileResponse getFileContent(String owner, String repo, String path, String branch) {
        validateCoordinates(owner, repo);
        if (!StringUtils.hasText(path)) {
            throw new IllegalArgumentException("File path is required");
        }
        String cleanPath = path.trim();
        if (isBinaryFile(cleanPath)) {
            throw new IllegalArgumentException("Binary files are not supported for text preview: " + cleanPath);
        }

        GitHubContentResponse payload = gitHubClientService.fetchContent(
                owner.trim(),
                repo.trim(),
                cleanPath,
                StringUtils.hasText(branch) ? branch.trim() : null
        );

        if (payload == null) {
            throw new GitHubApiException(HttpStatus.BAD_GATEWAY, "GitHub returned an empty file response");
        }
        if ("dir".equalsIgnoreCase(payload.type())) {
            throw new IllegalArgumentException("Requested path is a directory, not a file: " + cleanPath);
        }

        long size = payload.size() != null ? payload.size() : 0L;
        if (size > MAX_FILE_SIZE_BYTES) {
            throw new IllegalArgumentException("File exceeds maximum allowed size of 512 KB");
        }

        String decodedContent = payload.content() != null ? payload.content() : "";
        if ("base64".equalsIgnoreCase(payload.encoding()) && !decodedContent.isBlank()) {
            byte[] decoded = Base64.getMimeDecoder().decode(decodedContent);
            if (decoded.length > MAX_FILE_SIZE_BYTES) {
                throw new IllegalArgumentException("Decoded file exceeds maximum allowed size of 512 KB");
            }
            decodedContent = new String(decoded, StandardCharsets.UTF_8);
            size = decoded.length;
        }

        return new RepositoryFileResponse(
                payload.path() != null ? payload.path() : cleanPath,
                payload.name() != null ? payload.name() : extractFileName(cleanPath),
                decodedContent,
                "utf-8",
                size
        );
    }

    private RepositoryTreeNodeDTO toTreeNode(RepositoryFileDto file) {
        return new RepositoryTreeNodeDTO(
                file.path(),
                extractFileName(file.path()),
                file.type(),
                file.size(),
                file.sha()
        );
    }

    private String extractFileName(String path) {
        if (path == null) return "";
        int lastSlash = path.lastIndexOf('/');
        return lastSlash >= 0 ? path.substring(lastSlash + 1) : path;
    }

    private boolean isBinaryFile(String path) {
        String lower = path.toLowerCase();
        return BINARY_EXTENSIONS.stream().anyMatch(lower::endsWith);
    }

    private void validateCoordinates(String owner, String repo) {
        if (!StringUtils.hasText(owner) || !StringUtils.hasText(repo)) {
            throw new IllegalArgumentException("Repository owner and name are required");
        }
    }
}
