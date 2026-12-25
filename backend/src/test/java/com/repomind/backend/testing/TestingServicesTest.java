package com.repomind.backend.testing;

import com.repomind.backend.testing.dto.TestCaseResultDTO;
import com.repomind.backend.testing.dto.TestPerformanceDTO;
import com.repomind.backend.testing.entity.TestingRun;
import com.repomind.backend.testing.service.TestPerformanceAnalyzer;
import com.repomind.backend.testing.service.TestResultParser;
import com.repomind.backend.testing.service.TestResultParser.ParsedTestSummary;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class TestingServicesTest {

    private final TestResultParser parser = new TestResultParser();
    private final TestPerformanceAnalyzer perfAnalyzer = new TestPerformanceAnalyzer();

    @Test
    void parsesJUnitMavenSurefireOutput() {
        String logs = """
                [INFO] Running com.repomind.backend.scanner.SecurityScannersTest
                [INFO] Tests run: 6, Failures: 1, Errors: 0, Skipped: 1, Time elapsed: 1.450 s -- in com.repomind.backend.scanner.SecurityScannersTest
                [INFO] Results:
                [INFO] Tests run: 6, Failures: 1, Errors: 0, Skipped: 1
                """;
        ParsedTestSummary summary = parser.parse("JUnit", logs, 1);
        assertEquals(6, summary.totalTests());
        assertEquals(4, summary.passedTests());
        assertEquals(1, summary.failedTests());
        assertEquals(1, summary.skippedTests());
        assertEquals(1, summary.cases().size());
        assertEquals("FAILED", summary.cases().get(0).status());
    }

    @Test
    void parsesPytestAndVitestOutputs() {
        String pyLogs = "FAILED tests/test_auth.py::test_login - AssertionError: 401 != 200\n2 passed, 1 failed, 1 skipped in 0.85s";
        ParsedTestSummary py = parser.parse("Pytest", pyLogs, 1);
        assertEquals(4, py.totalTests());
        assertEquals(2, py.passedTests());
        assertEquals(1, py.failedTests());
        assertEquals(1, py.skippedTests());

        String vitestLogs = "Tests  1 failed | 5 passed | 1 skipped (7)";
        ParsedTestSummary vt = parser.parse("Vitest", vitestLogs, 1);
        assertEquals(7, vt.totalTests());
        assertEquals(5, vt.passedTests());
        assertEquals(1, vt.failedTests());
        assertEquals(1, vt.skippedTests());
    }

    @Test
    void performanceAnalyzerIdentifiesSlowTestsAndTrend() {
        List<TestCaseResultDTO> cases = List.of(
                new TestCaseResultDTO("FastTest", "FastTest", "PASSED", 120, null),
                new TestCaseResultDTO("SlowIntegrationTest", "SlowIntegrationTest", "PASSED", 2400, null)
        );
        TestingRun prev = new TestingRun();
        prev.setDurationMs(5000L);

        TestPerformanceDTO perf = perfAnalyzer.analyze(3200L, 45.0, 256.0, cases, Optional.of(prev));
        assertEquals("FASTER", perf.trend());
        assertEquals(-1800L, perf.deltaMs());
        assertEquals(1, perf.slowTests().size());
        assertTrue(perf.slowTests().get(0).contains("SlowIntegrationTest"));
    }

    @Test
    void parsesJUnitXmlReports() {
        String xml = """
                <testsuite name="SampleTest" tests="3" failures="1" errors="0" skipped="1">
                  <testcase classname="com.demo.SampleTest" name="testOk" time="0.120"/>
                  <testcase classname="com.demo.SampleTest" name="testFail" time="0.050">
                    <failure message="expected 200 but was 500"/>
                  </testcase>
                  <testcase classname="com.demo.SampleTest" name="testSkip" time="0.001">
                    <skipped/>
                  </testcase>
                </testsuite>
                """;
        ParsedTestSummary summary = parser.parseJUnitXml(xml);
        assertEquals(3, summary.totalTests());
        assertEquals(1, summary.passedTests());
        assertEquals(1, summary.failedTests());
        assertEquals(1, summary.skippedTests());
        assertEquals("FAILED", summary.cases().get(1).status());
        assertEquals("expected 200 but was 500", summary.cases().get(1).errorMessage());
    }
}
