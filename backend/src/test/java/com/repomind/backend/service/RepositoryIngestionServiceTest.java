package com.repomind.backend.service;

import com.repomind.backend.dto.RepositoryContentResponse;
import com.repomind.backend.dto.RepositoryFileDto;
import com.repomind.backend.dto.RepositoryRequest;
import com.repomind.backend.dto.RepositoryTreeResponse;
import com.repomind.backend.service.GitHubClientService.GitHubTreeResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RepositoryIngestionServiceTest {

    @Mock
    private GitHubClientService gitHubClientService;

    @Test
    void ingestsRepositoryAndReturnsSummaryResponse() {
        RepositoryIngestionService service = new RepositoryIngestionService(
                gitHubClientService,
                new FileFilteringService()
        );

        List<RepositoryFileDto> treeFiles = List.of(
                new RepositoryFileDto("pom.xml", "blob", 120, "sha-pom", "url1"),
                new RepositoryFileDto("README.md", "blob", 80, "sha-readme", "url2"),
                new RepositoryFileDto("assets/logo.png", "blob", 500, "sha-img", "url3")
        );

        when(gitHubClientService.fetchRepositoryTree("https://github.com/spring-projects/spring-petclinic", null))
                .thenReturn(new GitHubTreeResult("spring-projects", "spring-petclinic", "main", false, treeFiles));

        RepositoryTreeResponse response = service.ingestRepository(
                new RepositoryRequest("https://github.com/spring-projects/spring-petclinic", null)
        );

        assertEquals("spring-projects", response.owner());
        assertEquals("spring-petclinic", response.repository());
        assertEquals("main", response.defaultBranch());
        assertEquals(3, response.totalFiles());
        assertEquals(2, response.filteredFiles());
        assertEquals(List.of("README.md", "pom.xml"), response.selectedFiles());
        assertEquals("SUCCESS", response.status());
    }

    @Test
    void extractsFilteredFilesPreservingPathAndRepositoryName() {
        RepositoryIngestionService service = new RepositoryIngestionService(
                gitHubClientService,
                new FileFilteringService()
        );

        List<RepositoryFileDto> treeFiles = List.of(
                new RepositoryFileDto("pom.xml", "blob", 120, "sha-pom", "url1"),
                new RepositoryFileDto("README.md", "blob", 80, "sha-readme", "url2"),
                new RepositoryFileDto("assets/logo.png", "blob", 500, "sha-img", "url3")
        );

        when(gitHubClientService.fetchRepositoryTree("https://github.com/spring-projects/spring-petclinic", null))
                .thenReturn(new GitHubTreeResult("spring-projects", "spring-petclinic", "main", false, treeFiles));
        when(gitHubClientService.getFileContent(eq("spring-projects"), eq("spring-petclinic"), eq("sha-pom"), anyLong()))
                .thenReturn(Optional.of("<project>...</project>"));
        when(gitHubClientService.getFileContent(eq("spring-projects"), eq("spring-petclinic"), eq("sha-readme"), anyLong()))
                .thenReturn(Optional.of("# Spring PetClinic..."));

        RepositoryContentResponse response = service.extractRepositoryContent(
                new RepositoryRequest("https://github.com/spring-projects/spring-petclinic", null)
        );

        assertEquals("spring-petclinic", response.repository());
        assertEquals(2, response.files().size());
        assertEquals("README.md", response.files().get(0).path());
        assertEquals("# Spring PetClinic...", response.files().get(0).content());
        assertEquals("pom.xml", response.files().get(1).path());
        assertEquals("<project>...</project>", response.files().get(1).content());
    }
}
