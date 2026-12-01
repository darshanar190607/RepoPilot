package com.repomind.backend.service;

import com.repomind.backend.dto.RepositoryFileDto;
import com.repomind.backend.dto.RepositoryRequest;
import com.repomind.backend.dto.RepositoryTreeResponse;
import com.repomind.backend.service.GitHubClientService.GitHubTreeResult;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Coordinates repository ingestion by fetching the GitHub tree and applying file filtering.
 */
@Service
public class RepositoryIngestionService {

    private final GitHubClientService gitHubClientService;
    private final FileFilteringService fileFilteringService;

    public RepositoryIngestionService(
            GitHubClientService gitHubClientService,
            FileFilteringService fileFilteringService
    ) {
        this.gitHubClientService = gitHubClientService;
        this.fileFilteringService = fileFilteringService;
    }

    public RepositoryTreeResponse ingestRepository(RepositoryRequest request) {
        GitHubTreeResult treeResult = gitHubClientService.fetchRepositoryTree(request.url(), request.branch());
        List<RepositoryFileDto> filteredFiles = fileFilteringService.filterFiles(treeResult.files());

        return new RepositoryTreeResponse(
                treeResult.owner(),
                treeResult.repository(),
                treeResult.branch(),
                treeResult.files().size(),
                filteredFiles.size(),
                treeResult.truncated(),
                filteredFiles
        );
    }
}
