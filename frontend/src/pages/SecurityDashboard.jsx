import { useEffect, useState } from "react";
import { ShieldAlert, Play, Loader2, History as HistoryIcon, GitBranch } from "lucide-react";
import { securityService } from "../services/securityService";
import SecurityOverview from "../components/security/SecurityOverview";
import SecurityScore from "../components/security/SecurityScore";
import SeverityChart from "../components/security/SeverityChart";
import VulnerabilityTable from "../components/security/VulnerabilityTable";
import DependencyTable from "../components/security/DependencyTable";
import FindingDetails from "../components/security/FindingDetails";

const TABS = [
  { id: "ALL", label: "All Findings" },
  { id: "DEPENDENCY", label: "Dependencies" },
  { id: "SECRET", label: "Secrets" },
  { id: "CONFIG", label: "Configurations" },
  { id: "HISTORY", label: "Scan History" }
];

export default function SecurityDashboard() {
  const [repoUrl, setRepoUrl] = useState("");
  const [branch, setBranch] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [scanResult, setScanResult] = useState(null);
  const [history, setHistory] = useState([]);
  const [activeTab, setActiveTab] = useState("ALL");
  const [severityFilter, setSeverityFilter] = useState("ALL");
  const [selectedFinding, setSelectedFinding] = useState(null);

  useEffect(() => {
    loadHistory();
  }, []);

  async function loadHistory() {
    try {
      const items = await securityService.getHistory();
      setHistory(Array.isArray(items) ? items : []);
    } catch {
      // Ignore initial history load errors if backend is offline
    }
  }

  async function handleRunScan(e) {
    e.preventDefault();
    if (!repoUrl.trim()) {
      setError("Enter a GitHub repository URL to scan.");
      return;
    }
    setLoading(true);
    setError("");
    try {
      const data = await securityService.runScan({
        repoUrl: repoUrl.trim(),
        branch: branch.trim()
      });
      setScanResult(data);
      setActiveTab("ALL");
      setSeverityFilter("ALL");
      loadHistory();
    } catch (err) {
      setError(err.response?.data?.message || "Failed to run security scan.");
    } finally {
      setLoading(false);
    }
  }

  async function handleLoadHistoricalScan(scanId) {
    setLoading(true);
    setError("");
    try {
      const data = await securityService.getScan(scanId);
      setScanResult(data);
      setActiveTab("ALL");
    } catch (err) {
      setError(err.response?.data?.message || "Failed to load security scan.");
    } finally {
      setLoading(false);
    }
  }

  const findings = scanResult?.findings || [];
  const filteredFindings = findings.filter((f) => {
    const matchesCategory =
      activeTab === "ALL" || activeTab === "SECRET" || activeTab === "CONFIG"
        ? activeTab === "ALL" || f.category === activeTab
        : true;
    const matchesSeverity =
      severityFilter === "ALL" || (f.severity || "").toUpperCase() === severityFilter;
    return matchesCategory && matchesSeverity;
  });

  return (
    <div className="space-y-6">
      <div className="flex flex-col gap-2 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h1 className="flex items-center gap-2.5 text-2xl font-bold text-[#172B3A] dark:text-white">
            <ShieldAlert className="text-[#2878C8]" size={26} />
            Security Scanner
          </h1>
          <p className="mt-1 text-sm text-slate-500 dark:text-slate-400">
            Static scanning for dependency CVEs (OSV.dev), exposed secrets, and Docker/K8s/Terraform configs.
          </p>
        </div>
      </div>

      <form
        onSubmit={handleRunScan}
        className="rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-[#172338]"
      >
        <div className="grid gap-3 md:grid-cols-[1fr_200px_auto]">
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
            type="submit"
            disabled={loading}
            className="inline-flex items-center justify-center gap-2 rounded-xl bg-[#2878C8] px-5 py-2.5 text-sm font-semibold text-white transition hover:bg-[#1f65ac] disabled:opacity-60"
          >
            {loading ? <Loader2 size={16} className="animate-spin" /> : <Play size={16} />}
            {loading ? "Scanning..." : "Run Security Scan"}
          </button>
        </div>

        {error && (
          <p className="mt-3 rounded-xl bg-red-500/10 px-4 py-2.5 text-xs font-medium text-red-600 dark:text-red-400">
            {error}
          </p>
        )}
      </form>

      {scanResult && (
        <>
          <div className="flex flex-wrap items-center justify-between gap-2 text-xs text-slate-500 dark:text-slate-400">
            <span>
              Repository: <strong className="text-[#172B3A] dark:text-white">{scanResult.repositoryName}</strong>{" "}
              ({scanResult.branch})
            </span>
            <span>Scan ID: {scanResult.scanId}</span>
          </div>

          <SecurityOverview summary={scanResult.summary} />

          <div className="grid gap-4 lg:grid-cols-2">
            <SecurityScore score={scanResult.riskScore} totalFindings={scanResult.totalFindings} />
            <SeverityChart summary={scanResult.summary} />
          </div>
        </>
      )}

      <div className="flex flex-wrap items-center justify-between gap-3">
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

        {(activeTab === "ALL" || activeTab === "SECRET" || activeTab === "CONFIG") && scanResult && (
          <select
            value={severityFilter}
            onChange={(e) => setSeverityFilter(e.target.value)}
            className="rounded-xl border border-slate-200 bg-white px-3 py-2 text-xs font-semibold text-slate-700 dark:border-slate-800 dark:bg-[#172338] dark:text-slate-200"
          >
            <option value="ALL">All Severities</option>
            <option value="CRITICAL">Critical</option>
            <option value="HIGH">High</option>
            <option value="MEDIUM">Medium</option>
            <option value="LOW">Low</option>
          </select>
        )}
      </div>

      {activeTab === "HISTORY" ? (
        <div className="overflow-hidden rounded-2xl border border-slate-200 bg-white dark:border-slate-800 dark:bg-[#172338]">
          {history.length === 0 ? (
            <div className="p-8 text-center text-sm text-slate-500 dark:text-slate-400">
              No previous security scans recorded yet.
            </div>
          ) : (
            <table className="w-full text-left text-sm">
              <thead className="border-b border-slate-200 bg-slate-50 text-xs uppercase tracking-wider text-slate-500 dark:border-slate-800 dark:bg-[#0F172A]/60 dark:text-slate-400">
                <tr>
                  <th className="px-4 py-3">Repository</th>
                  <th className="px-4 py-3">Branch</th>
                  <th className="px-4 py-3">Risk Score</th>
                  <th className="px-4 py-3">Findings</th>
                  <th className="px-4 py-3 text-right">Action</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-200 dark:divide-slate-800">
                {history.map((item) => (
                  <tr key={item.scanId} className="hover:bg-slate-50 dark:hover:bg-slate-800/40">
                    <td className="px-4 py-3 font-medium text-[#172B3A] dark:text-white">
                      {item.repositoryName}
                    </td>
                    <td className="px-4 py-3 text-xs text-slate-500 dark:text-slate-400">
                      {item.branch}
                    </td>
                    <td className="px-4 py-3 font-semibold">{item.riskScore} / 100</td>
                    <td className="px-4 py-3 text-xs text-slate-600 dark:text-slate-300">
                      {item.totalFindings} total ({item.summary?.critical || 0}C / {item.summary?.high || 0}H)
                    </td>
                    <td className="px-4 py-3 text-right">
                      <button
                        type="button"
                        onClick={() => handleLoadHistoricalScan(item.scanId)}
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
      ) : activeTab === "DEPENDENCY" ? (
        <DependencyTable dependencies={scanResult?.dependencies || []} />
      ) : (
        <VulnerabilityTable findings={filteredFindings} onSelectFinding={setSelectedFinding} />
      )}

      <FindingDetails finding={selectedFinding} onClose={() => setSelectedFinding(null)} />
    </div>
  );
}
