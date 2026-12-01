package com.repomind.backend.service;

import com.repomind.backend.dto.ExtractedFileDto;
import com.repomind.backend.dto.RepositoryContentResponse;
import com.repomind.backend.dto.RepositoryFileDto;
import com.repomind.backend.dto.RepositoryRequest;
import com.repomind.backend.dto.RepositoryTreeResponse;
import com.repomind.backend.service.GitHubClientService.GitHubTreeResult;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Coordinates repository ingestion by fetching the GitHub tree, filtering files,
 * and extracting decoded text contents for AI analysis.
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
        GitHubTreeResult treeResult = gitHubClientService.fetchRepositoryTree(request.repoUrl(), request.branch());
        List<RepositoryFileDto> filteredFiles = fileFilteringService.filterFiles(treeResult.files());
        List<String> selectedFiles = filteredFiles.stream()
                .map(RepositoryFileDto::path)
                .toList();

        return new RepositoryTreeResponse(
                treeResult.owner(),
                treeResult.repository(),
                treeResult.branch(),
                treeResult.files().size(),
                filteredFiles.size(),
                selectedFiles,
                "SUCCESS"
        );
    }

    public RepositoryContentResponse extractRepositoryContent(RepositoryRequest request) {
        GitHubTreeResult treeResult = gitHubClientService.fetchRepositoryTree(request.repoUrl(), request.branch());
        List<RepositoryFileDto> filteredFiles = fileFilteringService.filterFiles(treeResult.files());

        List<ExtractedFileDto> extractedFiles = new ArrayList<>();
        for (RepositoryFileDto file : filteredFiles) {
            if (file.size() > FileFilteringService.MAX_FILE_SIZE_BYTES || file.sha() == null) {
                continue;
            }
            gitHubClientService.getFileContent(
                            treeResult.owner(),
                            treeResult.repository(),
                            file.sha(),
                            FileFilteringService.MAX_FILE_SIZE_BYTES
                    )
                    .ifPresent(content -> extractedFiles.add(new ExtractedFileDto(file.path(), content)));
        }

        return new RepositoryContentResponse(treeResult.repository(), extractedFiles);
    }
}
