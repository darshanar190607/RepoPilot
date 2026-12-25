package com.repomind.backend.testing.service;

import com.repomind.backend.testing.dto.TestCaseResultDTO;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses test runner console output (JUnit/Maven Surefire, Jest, Vitest, Pytest)
 * into normalized counts and individual test case results.
 */
@Service
public class TestResultParser {

    public record ParsedTestSummary(
            int totalTests,
            int passedTests,
            int failedTests,
            int skippedTests,
            List<TestCaseResultDTO> cases
    ) {
    }

    private static final Pattern MAVEN_SUMMARY = Pattern.compile(
            "Tests run:\\s*(\\d+),\\s*Failures:\\s*(\\d+),\\s*Errors:\\s*(\\d+),\\s*Skipped:\\s*(\\d+)"
    );
    private static final Pattern MAVEN_SUITE = Pattern.compile(
            "Tests run:\\s*(\\d+),\\s*Failures:\\s*(\\d+),\\s*Errors:\\s*(\\d+),\\s*Skipped:\\s*(\\d+),\\s*Time elapsed:\\s*([0-9.]+)\\s*s\\s*--\\s*in\\s*(\\S+)"
    );
    private static final Pattern PYTEST_PASSED = Pattern.compile("(\\d+)\\s+passed");
    private static final Pattern PYTEST_FAILED = Pattern.compile("(\\d+)\\s+failed");
    private static final Pattern PYTEST_SKIPPED = Pattern.compile("(\\d+)\\s+skipped");
    private static final Pattern PYTEST_FAIL_LINE = Pattern.compile("^FAILED\\s+(\\S+)\\s*-\\s*(.+)$", Pattern.MULTILINE);
    private static final Pattern JS_TESTS_LINE = Pattern.compile(
            "Tests:\\s*(?:(\\d+)\\s+failed,\\s*)?(?:(\\d+)\\s+skipped,\\s*)?(?:(\\d+)\\s+passed,\\s*)?(\\d+)\\s+total"
    );
    private static final Pattern VITEST_TESTS_LINE = Pattern.compile(
            "Tests\\s+(?:(\\d+)\\s+failed\\s*\\|\\s*)?(?:(\\d+)\\s+passed)?(?:\\s*\\|\\s*(\\d+)\\s+skipped)?"
    );

    public ParsedTestSummary parse(String framework, String logs, int exitCode) {
        if (logs == null || logs.isBlank()) {
            return new ParsedTestSummary(0, 0, exitCode == 0 ? 0 : 1, 0, List.of());
        }
        return switch (framework.toUpperCase()) {
            case "JUNIT" -> parseJUnit(logs, exitCode);
            case "PYTEST" -> parsePytest(logs, exitCode);
            default -> parseJsTests(logs, exitCode);
        };
    }

    /**
     * Parses a JUnit XML report (e.g., {@code target/surefire-reports/TEST-*.xml})
     * into individual test case results and aggregate counts.
     */
    public ParsedTestSummary parseJUnitXml(String xmlContent) {
        if (xmlContent == null || xmlContent.isBlank()) {
            return new ParsedTestSummary(0, 0, 0, 0, List.of());
        }
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setExpandEntityReferences(false);

            Document doc = factory.newDocumentBuilder().parse(
                    new ByteArrayInputStream(xmlContent.getBytes(StandardCharsets.UTF_8))
            );

            NodeList testcases = doc.getElementsByTagName("testcase");
            List<TestCaseResultDTO> cases = new ArrayList<>();
            int passed = 0, failed = 0, skipped = 0;

            for (int i = 0; i < testcases.getLength(); i++) {
                if (!(testcases.item(i) instanceof Element tc)) {
                    continue;
                }
                String name = tc.getAttribute("name");
                String suite = tc.getAttribute("classname");
                long durationMs = Math.round(parseDoubleOrZero(tc.getAttribute("time")) * 1000.0);

                NodeList failureNodes = tc.getElementsByTagName("failure");
                NodeList errorNodes = tc.getElementsByTagName("error");
                NodeList skippedNodes = tc.getElementsByTagName("skipped");

                if (failureNodes.getLength() > 0 || errorNodes.getLength() > 0) {
                    failed++;
                    Element errElem = (Element) (failureNodes.getLength() > 0 ? failureNodes.item(0) : errorNodes.item(0));
                    String msg = errElem.getAttribute("message");
                    if (msg == null || msg.isBlank()) {
                        msg = errElem.getTextContent().trim();
                    }
                    cases.add(new TestCaseResultDTO(name, suite, "FAILED", durationMs, msg));
                } else if (skippedNodes.getLength() > 0) {
                    skipped++;
                    cases.add(new TestCaseResultDTO(name, suite, "SKIPPED", durationMs, null));
                } else {
                    passed++;
                    cases.add(new TestCaseResultDTO(name, suite, "PASSED", durationMs, null));
                }
            }

            return new ParsedTestSummary(cases.size(), passed, failed, skipped, cases);
        } catch (Exception e) {
            return new ParsedTestSummary(0, 0, 0, 0, List.of());
        }
    }

    private double parseDoubleOrZero(String val) {
        try {
            return (val == null || val.isBlank()) ? 0.0 : Double.parseDouble(val);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private ParsedTestSummary parseJUnit(String logs, int exitCode) {
        List<TestCaseResultDTO> cases = new ArrayList<>();
        Matcher suiteMatcher = MAVEN_SUITE.matcher(logs);
        while (suiteMatcher.find()) {
            int run = Integer.parseInt(suiteMatcher.group(1));
            int fail = Integer.parseInt(suiteMatcher.group(2)) + Integer.parseInt(suiteMatcher.group(3));
            long ms = Math.round(Double.parseDouble(suiteMatcher.group(5)) * 1000.0);
            String suiteName = suiteMatcher.group(6);
            cases.add(new TestCaseResultDTO(
                    suiteName + " (" + run + " tests)",
                    suiteName,
                    fail > 0 ? "FAILED" : "PASSED",
                    ms,
                    fail > 0 ? fail + " test(s) failed in suite" : null
            ));
        }

        // Find the last overall "Tests run: ..." summary line
        Matcher totalMatcher = MAVEN_SUMMARY.matcher(logs);
        int total = 0, failed = 0, skipped = 0;
        while (totalMatcher.find()) {
            total = Integer.parseInt(totalMatcher.group(1));
            failed = Integer.parseInt(totalMatcher.group(2)) + Integer.parseInt(totalMatcher.group(3));
            skipped = Integer.parseInt(totalMatcher.group(4));
        }
        if (total == 0 && exitCode != 0) {
            failed = 1;
            total = 1;
        }
        int passed = Math.max(0, total - failed - skipped);
        return new ParsedTestSummary(total, passed, failed, skipped, cases);
    }

    private ParsedTestSummary parsePytest(String logs, int exitCode) {
        int passed = extractInt(PYTEST_PASSED, logs);
        int failed = extractInt(PYTEST_FAILED, logs);
        int skipped = extractInt(PYTEST_SKIPPED, logs);
        int total = passed + failed + skipped;

        List<TestCaseResultDTO> cases = new ArrayList<>();
        Matcher failMatcher = PYTEST_FAIL_LINE.matcher(logs);
        while (failMatcher.find()) {
            cases.add(new TestCaseResultDTO(
                    failMatcher.group(1),
                    "pytest",
                    "FAILED",
                    0,
                    failMatcher.group(2).trim()
            ));
        }
        if (total == 0 && exitCode != 0) {
            failed = 1;
            total = 1;
        }
        return new ParsedTestSummary(total, passed, failed, skipped, cases);
    }

    private ParsedTestSummary parseJsTests(String logs, int exitCode) {
        Matcher jestMatcher = JS_TESTS_LINE.matcher(logs);
        if (jestMatcher.find()) {
            int failed = parseOptionalInt(jestMatcher.group(1));
            int skipped = parseOptionalInt(jestMatcher.group(2));
            int passed = parseOptionalInt(jestMatcher.group(3));
            int total = parseOptionalInt(jestMatcher.group(4));
            return new ParsedTestSummary(total, passed, failed, skipped, List.of());
        }

        Matcher vitestMatcher = VITEST_TESTS_LINE.matcher(logs);
        if (vitestMatcher.find()) {
            int failed = parseOptionalInt(vitestMatcher.group(1));
            int passed = parseOptionalInt(vitestMatcher.group(2));
            int skipped = parseOptionalInt(vitestMatcher.group(3));
            int total = passed + failed + skipped;
            if (total > 0) {
                return new ParsedTestSummary(total, passed, failed, skipped, List.of());
            }
        }

        if (exitCode != 0) {
            return new ParsedTestSummary(1, 0, 1, 0, List.of());
        }
        return new ParsedTestSummary(0, 0, 0, 0, List.of());
    }

    private int extractInt(Pattern pattern, String text) {
        Matcher m = pattern.matcher(text);
        int val = 0;
        while (m.find()) {
            val = Integer.parseInt(m.group(1));
        }
        return val;
    }

    private int parseOptionalInt(String group) {
        return group == null || group.isBlank() ? 0 : Integer.parseInt(group);
    }
}
