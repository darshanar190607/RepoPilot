package com.repomind.backend.scanner;

/**
 * Represents a normalized third-party dependency extracted from a manifest or lockfile.
 */
public record ParsedDependency(
        String name,
        String version,
        String ecosystem,
        String filePath
) {
}
