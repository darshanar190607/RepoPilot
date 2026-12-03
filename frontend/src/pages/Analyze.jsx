import { useState } from "react";
import {
  Sparkles,
  Layers,
  MonitorPlay,
  AlertCircle,
  CheckCircle2,
  FileCode2,
  MessageSquareCode
} from "lucide-react";
import { useNavigate } from "react-router-dom";
import RepositoryInput from "../components/repository/RepositoryInput";
import TechnologyStack from "../components/repository/TechnologyStack";
import Loader from "../components/common/Loader";
import {
  analyzeRepository,
  ingestRepository,
  extractRepositoryContent
} from "../services/repositoryService";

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
  const navigate = useNavigate();
  const [repoUrl, setRepoUrl] = useState("");
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState("");
  const [ingestData, setIngestData] = useState(null);
  const [result, setResult] = useState(null);

  const handleAnalyze = async (e) => {
    e.preventDefault();
    const trimmedUrl = repoUrl.trim();
    if (!trimmedUrl) return;

    setIsLoading(true);
    setError("");
    setIngestData(null);
    setResult(null);

    try {
      const analysis = await analyzeRepository(trimmedUrl);
      setResult(analysis);
    } catch (err) {
      const message =
        err?.response?.data?.message ||
        err?.message ||
        "Could not connect to the backend analysis service.";
      setError(message);
    } finally {
      setIsLoading(false);
    }
  };

  const handleExtractPreview = async () => {
    const trimmedUrl = repoUrl.trim();
    if (!trimmedUrl) return;
    try {
      await extractRepositoryContent(trimmedUrl);
    } catch {
      // Optional extract pre-warm
    }
  };

  return (
    <div className="space-y-6">
      <RepositoryInput
        repoUrl={repoUrl}
        onChange={setRepoUrl}
        onSubmit={handleAnalyze}
        isLoading={isLoading}
      />

      {isLoading && <Loader />}

      {error && (
        <div className="mx-auto flex max-w-3xl items-start gap-3 rounded-2xl border border-rose-200 bg-rose-50 p-4 text-sm text-rose-800 dark:border-rose-900/50 dark:bg-rose-950/40 dark:text-rose-300">
          <AlertCircle size={18} className="mt-0.5 shrink-0" />
          <div>
            <p className="font-semibold">Analysis Request Failed</p>
            <p className="mt-0.5 text-xs opacity-90">{error}</p>
          </div>
        </div>
      )}

      {result && (
        <div className="mx-auto max-w-4xl space-y-5">
          <div className="rounded-2xl border border-emerald-200 bg-white p-6 dark:border-emerald-900/50 dark:bg-[#172338]">
            <div className="flex flex-wrap items-center justify-between gap-4">
              <div className="flex items-center gap-2.5">
                <CheckCircle2 size={20} className="text-[#35A58A]" />
                <div>
                  <h2 className="text-lg font-bold text-[#172B3A] dark:text-white">
                    {ingestData
                      ? `${ingestData.owner}/${ingestData.repository}`
                      : repoUrl}
                  </h2>
                  {ingestData && (
                    <p className="text-xs text-[#64748B] dark:text-slate-400">
                      Branch: {ingestData.defaultBranch} • {ingestData.filteredFiles} of{" "}
                      {ingestData.totalFiles} files selected
                    </p>
                  )}
                </div>
              </div>

              <div className="flex items-center gap-2">
                <button
                  type="button"
                  onClick={() => {
                    handleExtractPreview();
                    navigate("/architecture", { state: { result, ingestData } });
                  }}
                  className="rounded-xl bg-[#2878C8] px-3.5 py-2 text-xs font-semibold text-white transition hover:bg-[#1f65ac]"
                >
                  View Architecture
                </button>
              </div>
            </div>

            {result.projectOverview && (
              <p className="mt-4 text-sm leading-relaxed text-[#172B3A] dark:text-slate-200">
                {result.projectOverview}
              </p>
            )}

            {result.problemStatement && (
              <p className="mt-2 text-xs leading-relaxed text-[#64748B] dark:text-slate-400">
                <span className="font-semibold text-[#173B57] dark:text-slate-300">
                  Problem Statement:{" "}
                </span>
                {result.problemStatement}
              </p>
            )}

            {Array.isArray(result.keyFeatures) && result.keyFeatures.length > 0 && (
              <div className="mt-4">
                <h3 className="mb-2 text-xs font-semibold uppercase tracking-wider text-[#64748B] dark:text-slate-400">
                  Key Features
                </h3>
                <ul className="grid gap-2 sm:grid-cols-2">
                  {result.keyFeatures.map((feature) => (
                    <li
                      key={feature}
                      className="flex items-start gap-2 rounded-xl bg-[#F4F7FA] px-3 py-2 text-xs text-[#172B3A] dark:bg-[#111C30] dark:text-slate-200"
                    >
                      <CheckCircle2 size={14} className="mt-0.5 shrink-0 text-[#35A58A]" />
                      <span>{feature}</span>
                    </li>
                  ))}
                </ul>
              </div>
            )}
          </div>

          <TechnologyStack techStack={result.techStack} />

          {Array.isArray(result.importantFiles) && result.importantFiles.length > 0 && (
            <div className="rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-[#172338]">
              <div className="mb-3 flex items-center gap-2">
                <FileCode2 size={18} className="text-[#2878C8]" />
                <h3 className="text-sm font-semibold text-[#172B3A] dark:text-white">
                  Important Files
                </h3>
              </div>
              <div className="flex flex-wrap gap-2">
                {result.importantFiles.map((file) => (
                  <span
                    key={file}
                    className="rounded-lg bg-[#F4F7FA] px-2.5 py-1 font-mono text-xs text-[#173B57] dark:bg-[#111C30] dark:text-slate-300"
                  >
                    {file}
                  </span>
                ))}
              </div>
            </div>
          )}

          {Array.isArray(result.technicalQuestions) &&
            result.technicalQuestions.length > 0 && (
              <div className="rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-[#172338]">
                <div className="mb-3 flex items-center gap-2">
                  <MessageSquareCode size={18} className="text-[#2878C8]" />
                  <h3 className="text-sm font-semibold text-[#172B3A] dark:text-white">
                    AI Technical Interview Questions
                  </h3>
                </div>
                <div className="space-y-3">
                  {result.technicalQuestions.map((qa, idx) => (
                    <div
                      key={idx}
                      className="rounded-xl border border-slate-100 bg-[#F4F7FA]/60 p-3.5 dark:border-slate-800 dark:bg-[#111C30]"
                    >
                      <div className="flex items-start justify-between gap-2">
                        <p className="text-xs font-semibold text-[#172B3A] dark:text-white">
                          {qa.question}
                        </p>
                        {qa.difficulty && (
                          <span className="shrink-0 rounded-full bg-blue-50 px-2 py-0.5 text-[10px] font-semibold text-[#2878C8] dark:bg-blue-950/60 dark:text-blue-300">
                            {qa.difficulty}
                          </span>
                        )}
                      </div>
                      <p className="mt-1.5 text-xs leading-relaxed text-[#64748B] dark:text-slate-400">
                        {qa.answer}
                      </p>
                    </div>
                  ))}
                </div>
              </div>
            )}
        </div>
      )}

      <section className="mx-auto grid max-w-3xl gap-4 sm:grid-cols-3">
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
