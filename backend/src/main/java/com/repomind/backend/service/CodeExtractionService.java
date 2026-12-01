package com.repomind.backend.service;

import com.repomind.backend.dto.GitHubBlobResponse;
import com.repomind.backend.dto.RepositoryFileDto;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Downloads GitHub blob contents for selected repository files and decodes Base64 payloads into UTF-8 text.
 */
@Service
public class CodeExtractionService {

    private final GitHubClientService githubClientService;

    public CodeExtractionService(GitHubClientService githubClientService) {
        this.githubClientService = githubClientService;
    }

    public String extractCode(
            String owner,
            String repository,
            RepositoryFileDto file
    ) {
        GitHubBlobResponse blob = githubClientService.fetchBlob(
                owner,
                repository,
                file.sha()
        );

        if (blob == null || !"base64".equalsIgnoreCase(blob.encoding())) {
            throw new IllegalArgumentException("Unsupported GitHub blob encoding");
        }

        if (blob.content() == null) {
            return "";
        }

        byte[] decodedBytes = Base64.getMimeDecoder().decode(blob.content());
        return new String(decodedBytes, StandardCharsets.UTF_8);
    }
}
