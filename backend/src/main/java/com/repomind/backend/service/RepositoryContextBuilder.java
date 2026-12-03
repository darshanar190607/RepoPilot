package com.repomind.backend.service;

import com.repomind.backend.dto.RepositoryContextDto;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Formats extracted repository files into a single bounded prompt context while preserving file paths.
 */
@Service
public class RepositoryContextBuilder {

    private static final int MAX_CONTEXT_CHARS = 48_000; // ~12,000 tokens at ~4 chars/token

    public String buildContext(List<RepositoryContextDto.ExtractedFile> files) {
        StringBuilder context = new StringBuilder();

        for (RepositoryContextDto.ExtractedFile file : files) {
            if (file.content() == null || file.content().isBlank()) {
                continue;
            }

            String entry = "\n\nFILE: " + file.path() + "\nCONTENT:\n" + file.content();
            if (context.length() + entry.length() > MAX_CONTEXT_CHARS) {
                continue;
            }
            context.append(entry);
        }

        return context.toString();
    }
}
