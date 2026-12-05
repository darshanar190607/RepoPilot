import { useState } from "react";
import {
  Sparkles,
  Layers,
  MonitorPlay,
  AlertCircle,
  RotateCcw
} from "lucide-react";
import RepositoryInput from "../components/repository/RepositoryInput";
import GitHubMetadataCard from "../components/repository/GitHubMetadataCard";
import AnalysisResults from "../components/repository/AnalysisResults";
import Loader from "../components/common/Loader";
import useRepositoryAnalysis from "../hooks/useRepositoryAnalysis";

const FEATURES = [
  {
    title: "Deep Analysis",
    description: "Understand the code",
    icon: Sparkles
  },
  {
    title: "Tech Stack",
    description: "Know the technologies",
    icon: Layers
  },
  {
    title: "Live Preview",
    description: "Run the project",
    icon: MonitorPlay
  }
];

function Analyze() {
  const [repoUrl, setRepoUrl] = useState("");
  const [branch, setBranch] = useState("");
  const {
    loading,
    loadingMessage,
    ingestResult,
    result,
    error,
    validate,
    analyze
  } = useRepositoryAnalysis();

  const handleAnalyze = async (e) => {
    e.preventDefault();
    await analyze(repoUrl.trim(), branch.trim());
  };

  return (
    <div className="space-y-6">
      <RepositoryInput
        repoUrl={repoUrl}
        branch={branch}
        onChange={setRepoUrl}
        onBranchChange={setBranch}
        onValidate={() => validate(repoUrl.trim(), branch.trim())}
        onSubmit={handleAnalyze}
        isLoading={loading}
      />

      {loading && (
        <Loader
          message={
            loadingMessage ||
            "Analyzing repository — Extracting repository context and generating insights..."
          }
        />
      )}

      {error && (
        <div className="mx-auto flex max-w-4xl flex-wrap items-center justify-between gap-4 rounded-2xl border border-rose-200 bg-rose-50 p-4 text-sm text-rose-800 dark:border-rose-900/50 dark:bg-rose-950/40 dark:text-rose-300">
          <div className="flex items-start gap-3">
            <AlertCircle size={18} className="mt-0.5 shrink-0" />
            <div>
              <p className="font-semibold">Unable to analyze repository</p>
              <p className="mt-0.5 text-xs opacity-90">{error}</p>
            </div>
          </div>

          <button
            type="button"
            onClick={() => analyze(repoUrl.trim(), branch.trim())}
            className="inline-flex items-center gap-1.5 rounded-xl bg-rose-600 px-3.5 py-2 text-xs font-semibold text-white transition hover:bg-rose-700"
          >
            <RotateCcw size={14} />
            Retry Analysis
          </button>
        </div>
      )}

      <GitHubMetadataCard ingestData={ingestResult} />

      <AnalysisResults result={result} repoUrl={repoUrl.trim()} />

      <section className="mx-auto grid max-w-4xl gap-4 sm:grid-cols-3">
        {FEATURES.map((item) => {
          const Icon = item.icon;
          return (
            <div
              key={item.title}
              className="flex items-center gap-3.5 rounded-2xl border border-slate-200 bg-white p-4 dark:border-slate-800 dark:bg-[#172338]"
            >
              <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-blue-50 text-[#2878C8] dark:bg-blue-950/60 dark:text-blue-400">
                <Icon size={20} />
              </div>
              <div>
                <p className="text-sm font-semibold text-[#172B3A] dark:text-white">
                  {item.title}
                </p>
                <p className="text-xs text-[#64748B] dark:text-slate-400">
                  {item.description}
                </p>
              </div>
            </div>
          );
        })}
      </section>
    </div>
  );
}

export default Analyze;
