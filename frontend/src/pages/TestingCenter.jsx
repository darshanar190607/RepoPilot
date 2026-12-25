import { useEffect, useState } from "react";
import { FlaskConical, Play, Search, Loader2, GitBranch, History as HistoryIcon } from "lucide-react";
import { testingService } from "../services/testingService";
import TestingOverview from "../components/testing/TestingOverview";
import TestResults from "../components/testing/TestResults";
import TestLogs from "../components/testing/TestLogs";
import PerformanceCharts from "../components/testing/PerformanceCharts";
import AIExplanation from "../components/testing/AIExplanation";

const TABS = [
  { id: "RESULTS", label: "Test Results" },
  { id: "PERFORMANCE", label: "Performance" },
  { id: "AI", label: "AI Failure Analysis" },
  { id: "LOGS", label: "Execution Logs" },
  { id: "HISTORY", label: "Run History" }
];

export default function TestingCenter() {
  const [repoUrl, setRepoUrl] = useState("");
  const [branch, setBranch] = useState("");
  const [detecting, setDetecting] = useState(false);
  const [running, setRunning] = useState(false);
  const [error, setError] = useState("");
  const [detected, setDetected] = useState(null);
  const [activeRun, setActiveRun] = useState(null);
  const [history, setHistory] = useState([]);
  const [activeTab, setActiveTab] = useState("RESULTS");

  useEffect(() => {
    loadHistory();
  }, []);

  async function loadHistory() {
    try {
      const data = await testingService.getRuns();
      setHistory(Array.isArray(data) ? data : []);
    } catch {
      // Ignore if backend is offline
    }
  }

  async function handleDetect() {
    if (!repoUrl.trim()) {
      setError("Enter a GitHub repository URL first.");
      return;
    }
    setDetecting(true);
    setError("");
    try {
      const data = await testingService.detectFramework({
        repoUrl: repoUrl.trim(),
        branch: branch.trim()
      });
      setDetected(data);
    } catch (err) {
      setError(err.response?.data?.message || "Failed to detect testing framework.");
    } finally {
      setDetecting(false);
    }
  }

  async function handleRunTests(e) {
    e.preventDefault();
    if (!repoUrl.trim()) {
      setError("Enter a GitHub repository URL to run tests.");
      return;
    }
    setRunning(true);
    setError("");
    try {
      const data = await testingService.runTests({
        repoUrl: repoUrl.trim(),
        branch: branch.trim()
      });
      setActiveRun(data);
      setActiveTab(data.aiExplanation ? "AI" : "RESULTS");
      loadHistory();
    } catch (err) {
      setError(err.response?.data?.message || "Test execution failed.");
    } finally {
      setRunning(false);
    }
  }

  async function handleOpenHistoricalRun(runId) {
    setRunning(true);
    setError("");
    try {
      const data = await testingService.getRun(runId);
      setActiveRun(data);
      setActiveTab("RESULTS");
    } catch (err) {
      setError(err.response?.data?.message || "Failed to load test run.");
    } finally {
      setRunning(false);
    }
  }

  return (
    <div className="space-y-6">
      <div>
        <h1 className="flex items-center gap-2.5 text-2xl font-bold text-[#172B3A] dark:text-white">
          <FlaskConical className="text-[#2878C8]" size={26} />
          Testing Center
        </h1>
        <p className="mt-1 text-sm text-slate-500 dark:text-slate-400">
          Auto-detect JUnit, Vitest, Jest, or Pytest, run tests in network-isolated Docker containers, track performance, and get AI failure analysis.
        </p>
      </div>

      <form
        onSubmit={handleRunTests}
        className="rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-[#172338]"
      >
        <div className="grid gap-3 md:grid-cols-[1fr_190px_auto_auto]">
          <input
            type="url"
            value={repoUrl}
            onChange={(e) => setRepoUrl(e.target.value)}
            placeholder="https://github.com/owner/repository"
            className="w-full rounded-xl border border-slate-200 bg-slate-50 px-4 py-2.5 text-sm text-[#172B3A] outline-none focus:border-[#2878C8] dark:border-slate-700 dark:bg-[#0F172A] dark:text-white"
          />
          <div className="relative">
            <GitBranch size={15} className="absolute top-3 left-3 text-slate-400" />
            <input
              type="text"
              value={branch}
              onChange={(e) => setBranch(e.target.value)}
              placeholder="Branch (optional)"
              className="w-full rounded-xl border border-slate-200 bg-slate-50 py-2.5 pr-3 pl-9 text-sm text-[#172B3A] outline-none focus:border-[#2878C8] dark:border-slate-700 dark:bg-[#0F172A] dark:text-white"
            />
          </div>
          <button
            type="button"
            onClick={handleDetect}
            disabled={detecting || running}
            className="inline-flex items-center justify-center gap-2 rounded-xl border border-slate-200 px-4 py-2.5 text-sm font-semibold text-slate-700 transition hover:bg-slate-50 disabled:opacity-60 dark:border-slate-700 dark:text-slate-200 dark:hover:bg-slate-800"
          >
            {detecting ? <Loader2 size={16} className="animate-spin" /> : <Search size={16} />}
            Detect
          </button>
          <button
            type="submit"
            disabled={running || detecting}
            className="inline-flex items-center justify-center gap-2 rounded-xl bg-[#2878C8] px-5 py-2.5 text-sm font-semibold text-white transition hover:bg-[#1f65ac] disabled:opacity-60"
          >
            {running ? <Loader2 size={16} className="animate-spin" /> : <Play size={16} />}
            {running ? "Running Tests..." : "Run Tests"}
          </button>
        </div>

        {error && (
          <p className="mt-3 rounded-xl bg-red-500/10 px-4 py-2.5 text-xs font-medium text-red-600 dark:text-red-400">
            {error}
          </p>
        )}

        {detected && (
          <div className="mt-4 rounded-xl border border-slate-200 bg-slate-50 p-4 dark:border-slate-800 dark:bg-[#0F172A]/60">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <p className="text-sm font-semibold text-[#172B3A] dark:text-white">
                Detected: {detected.framework} ({detected.language})
              </p>
              <span className="rounded-lg bg-blue-500/10 px-2.5 py-0.5 text-xs font-semibold text-[#2878C8]">
                {detected.testFiles?.length || 0} test files found
              </span>
            </div>
            <p className="mt-1 text-xs text-slate-500 dark:text-slate-400">{detected.message}</p>
          </div>
        )}
      </form>

      {activeRun && <TestingOverview run={activeRun} />}

      <div className="flex flex-wrap gap-2">
        {TABS.map((tab) => (
          <button
            key={tab.id}
            type="button"
            onClick={() => setActiveTab(tab.id)}
            className={`rounded-xl px-4 py-2 text-xs font-semibold transition ${
              activeTab === tab.id
                ? "bg-[#2878C8] text-white"
                : "border border-slate-200 bg-white text-slate-600 hover:bg-slate-50 dark:border-slate-800 dark:bg-[#172338] dark:text-slate-300"
            }`}
          >
            {tab.label}
          </button>
        ))}
      </div>

      {activeTab === "RESULTS" && <TestResults results={activeRun?.results || []} />}
      {activeTab === "PERFORMANCE" && <PerformanceCharts performance={activeRun?.performance} />}
      {activeTab === "AI" && <AIExplanation explanation={activeRun?.aiExplanation} />}
      {activeTab === "LOGS" && <TestLogs logs={activeRun?.logs} />}
      {activeTab === "HISTORY" && (
        <div className="overflow-hidden rounded-2xl border border-slate-200 bg-white dark:border-slate-800 dark:bg-[#172338]">
          {history.length === 0 ? (
            <div className="p-8 text-center text-sm text-slate-500 dark:text-slate-400">
              No previous test runs recorded yet.
            </div>
          ) : (
            <table className="w-full text-left text-sm">
              <thead className="border-b border-slate-200 bg-slate-50 text-xs uppercase tracking-wider text-slate-500 dark:border-slate-800 dark:bg-[#0F172A]/60 dark:text-slate-400">
                <tr>
                  <th className="px-4 py-3">Repository</th>
                  <th className="px-4 py-3">Framework</th>
                  <th className="px-4 py-3">Status</th>
                  <th className="px-4 py-3">Pass / Fail</th>
                  <th className="px-4 py-3">Duration</th>
                  <th className="px-4 py-3 text-right">Action</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-200 dark:divide-slate-800">
                {history.map((item) => (
                  <tr key={item.runId} className="hover:bg-slate-50 dark:hover:bg-slate-800/40">
                    <td className="px-4 py-3 font-medium text-[#172B3A] dark:text-white">
                      {item.repositoryName}
                    </td>
                    <td className="px-4 py-3 text-xs text-slate-500 dark:text-slate-400">
                      {item.framework}
                    </td>
                    <td className="px-4 py-3 text-xs font-bold">{item.status}</td>
                    <td className="px-4 py-3 text-xs text-slate-600 dark:text-slate-300">
                      {item.passedTests} / {item.failedTests}
                    </td>
                    <td className="px-4 py-3 font-mono text-xs">
                      {((item.durationMs || 0) / 1000).toFixed(2)}s
                    </td>
                    <td className="px-4 py-3 text-right">
                      <button
                        type="button"
                        onClick={() => handleOpenHistoricalRun(item.runId)}
                        className="inline-flex items-center gap-1.5 rounded-lg border border-slate-200 px-3 py-1.5 text-xs font-semibold text-[#2878C8] hover:bg-blue-50 dark:border-slate-700 dark:hover:bg-slate-800"
                      >
                        <HistoryIcon size={14} />
                        Open
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      )}
    </div>
  );
}
