package com.repomind.backend.service;

import com.repomind.backend.dto.RepositoryContextDto;
import com.repomind.backend.dto.RepositoryFileDto;
import com.repomind.backend.exception.GitHubApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Orchestrates file filtering, environment detection, code extraction, and token-budgeted
 * context assembly for downstream AI analysis.
 */
@Service
public class ContextPreparationService {

    static final int MAX_FILES = 80;
    static final int MAX_TOTAL_TOKENS = 12_000;

    private final FileFilteringService filteringService;
    private final CodeExtractionService extractionService;
    private final EnvironmentDetectionService detectionService;

    public ContextPreparationService(
            FileFilteringService filteringService,
            CodeExtractionService extractionService,
            EnvironmentDetectionService detectionService
    ) {
        this.filteringService = filteringService;
        this.extractionService = extractionService;
        this.detectionService = detectionService;
    }

    public RepositoryContextDto prepareContext(
            String owner,
            String repository,
            String repositoryUrl,
            List<RepositoryFileDto> allFiles
    ) {
        List<RepositoryFileDto> filteredFiles = filteringService.filterFiles(allFiles);

        Map<String, List<String>> environment = detectionService.detect(
                filteredFiles.stream()
                        .map(RepositoryFileDto::path)
                        .toList()
        );

        List<RepositoryContextDto.ExtractedFile> extracted = new ArrayList<>();
        StringBuilder context = new StringBuilder();
        int estimatedTokens = 0;

        for (RepositoryFileDto file : filteredFiles) {
            if (extracted.size() >= MAX_FILES) {
                break;
            }

            String code;
            try {
                code = extractionService.extractCode(owner, repository, file);
            } catch (GitHubApiException ex) {
                int codeValue = ex.getStatus().value();
                if (codeValue == HttpStatus.UNAUTHORIZED.value()
                        || codeValue == HttpStatus.FORBIDDEN.value()
                        || codeValue == HttpStatus.TOO_MANY_REQUESTS.value()) {
                    throw ex;
                }
                continue;
            } catch (Exception ex) {
                // Skip a file that cannot be retrieved or decoded.
                continue;
            }

            if (code == null || code.isBlank()) {
                continue;
            }

            int fileTokens = estimateTokens(code);
            if (estimatedTokens + fileTokens > MAX_TOTAL_TOKENS) {
                continue;
            }

            String language = detectLanguage(file.path());

            context.append("\n\n")
                    .append("FILE: ")
                    .append(file.path())
                    .append("\n")
                    .append(code);

            extracted.add(new RepositoryContextDto.ExtractedFile(
                    file.path(),
                    language,
                    code,
                    fileTokens
            ));

            estimatedTokens += fileTokens;
        }

        return new RepositoryContextDto(
                repositoryUrl,
                new ArrayList<>(environment.keySet()),
                environment,
                extracted,
                allFiles.size(),
                extracted.size(),
                estimatedTokens,
                context.toString()
        );
    }

    private int estimateTokens(String text) {
        return (int) Math.ceil(text.length() / 4.0);
    }

    private String detectLanguage(String path) {
        int index = path.lastIndexOf('.');
        if (index == -1) {
            return "Unknown";
        }

        return switch (path.substring(index + 1).toLowerCase(Locale.ROOT)) {
            case "java" -> "Java";
            case "py" -> "Python";
            case "js" -> "JavaScript";
            case "jsx" -> "React JSX";
            case "ts" -> "TypeScript";
            case "tsx" -> "React TSX";
            case "html" -> "HTML";
            case "css", "scss" -> "CSS";
            case "sql" -> "SQL";
            case "xml" -> "XML";
            case "json" -> "JSON";
            case "yml", "yaml" -> "YAML";
            case "md" -> "Markdown";
            case "tf" -> "Terraform";
            case "go" -> "Go";
            case "rs" -> "Rust";
            default -> "Other";
        };
    }
}
