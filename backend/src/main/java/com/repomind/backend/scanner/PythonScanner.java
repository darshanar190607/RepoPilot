package com.repomind.backend.scanner;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Extracts Python dependencies from {@code requirements.txt}.
 */
@Component
public class PythonScanner {

    private static final String ECOSYSTEM = "PyPI";
    private static final Pattern REQ_PATTERN =
            Pattern.compile("^([A-Za-z0-9_.-]+)(?:\\[[^\\]]+\\])?\\s*(?:==|>=|<=|~=)\\s*([0-9][A-Za-z0-9_.-]*)");

    public List<ParsedDependency> parseRequirementsTxt(String filePath, String content) {
        List<ParsedDependency> deps = new ArrayList<>();
        if (content == null || content.isBlank()) {
            return deps;
        }
        for (String rawLine : content.split("\\R")) {
            String line = rawLine.trim();
            if (line.isEmpty() || line.startsWith("#") || line.startsWith("-")) {
                continue;
            }
            int commentIdx = line.indexOf('#');
            if (commentIdx > 0) {
                line = line.substring(0, commentIdx).trim();
            }
            Matcher matcher = REQ_PATTERN.matcher(line);
            if (matcher.find()) {
                deps.add(new ParsedDependency(
                        matcher.group(1),
                        matcher.group(2),
                        ECOSYSTEM,
                        filePath
                ));
            }
        }
        return deps;
    }
}
