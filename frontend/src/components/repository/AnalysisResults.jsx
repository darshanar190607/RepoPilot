import { FileCode2, MessageSquareCode, Layers, Server } from "lucide-react";
import TechnologyStack from "./TechnologyStack";
import AnalysisHeader from "../analysis/AnalysisHeader";
import AnalysisOverview from "../analysis/AnalysisOverview";
import ScoreCard from "../analysis/ScoreCard";
import SeverityChart from "../analysis/SeverityChart";
import FindingCard from "../analysis/FindingCard";
import RecommendationList from "../analysis/RecommendationList";

export default function AnalysisResults({ result, repoUrl }) {
  if (!result) return null;

  const handleDownloadReport = () => {
    const blob = new Blob([JSON.stringify(result, null, 2)], {
      type: "application/json"
    });
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = "repomind-analysis-report.json";
    a.click();
    URL.revokeObjectURL(url);
  };

  const questions = [
    ...(Array.isArray(result.technicalQuestions) ? result.technicalQuestions : []),
    ...(Array.isArray(result.hrQuestions) ? result.hrQuestions : [])
  ];

  return (
    <div className="mx-auto max-w-4xl space-y-5">
      <AnalysisHeader
        repoUrl={repoUrl}
        result={result}
        onDownload={handleDownloadReport}
      />

      <ScoreCard score={result.overallScore} />

      <AnalysisOverview result={result} />

      <TechnologyStack techStack={result.techStack} />

      <SeverityChart findings={result.findings} />

      {Array.isArray(result.findings) && result.findings.length > 0 && (
        <div className="space-y-3 rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-[#172338]">
          <h3 className="text-sm font-semibold text-[#172B3A] dark:text-white">
            Findings ({result.findings.length})
          </h3>
          <div className="space-y-2.5">
            {result.findings.map((finding, idx) => (
              <FindingCard key={idx} finding={finding} />
            ))}
          </div>
        </div>
      )}

      <RecommendationList recommendations={result.recommendations} />

      {result.architecture && (
        <div className="rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-[#172338]">
          <div className="mb-3 flex items-center gap-2">
            <Layers size={18} className="text-[#2878C8]" />
            <h3 className="text-sm font-semibold text-[#172B3A] dark:text-white">
              Architecture
              {result.architecture.architectureType
                ? ` — ${result.architecture.architectureType}`
                : ""}
            </h3>
          </div>

          {result.architecture.explanation && (
            <p className="text-xs leading-relaxed text-[#64748B] dark:text-slate-300">
              {result.architecture.explanation}
            </p>
          )}

          {Array.isArray(result.architecture.components) &&
            result.architecture.components.length > 0 && (
              <div className="mt-3 flex flex-wrap gap-2">
                {result.architecture.components.map((comp) => (
                  <span
                    key={comp}
                    className="rounded-lg bg-[#F4F7FA] px-2.5 py-1 text-xs font-medium text-[#173B57] dark:bg-[#111C30] dark:text-slate-300"
                  >
                    {comp}
                  </span>
                ))}
              </div>
            )}
        </div>
      )}

      {Array.isArray(result.apiEndpoints) && result.apiEndpoints.length > 0 && (
        <div className="rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-[#172338]">
          <div className="mb-3 flex items-center gap-2">
            <Server size={18} className="text-[#35A58A]" />
            <h3 className="text-sm font-semibold text-[#172B3A] dark:text-white">
              Discovered API Endpoints
            </h3>
          </div>
          <div className="space-y-2">
            {result.apiEndpoints.map((ep, idx) => (
              <div
                key={idx}
                className="flex flex-wrap items-center justify-between gap-2 rounded-xl bg-[#F4F7FA] px-3 py-2 text-xs dark:bg-[#111C30]"
              >
                <div className="flex items-center gap-2">
                  <span className="rounded bg-[#2878C8] px-2 py-0.5 text-[10px] font-bold text-white">
                    {ep.method || "GET"}
                  </span>
                  <code className="font-mono font-semibold text-[#172B3A] dark:text-white">
                    {ep.endpoint}
                  </code>
                </div>
                {ep.purpose && (
                  <span className="text-[#64748B] dark:text-slate-400">
                    {ep.purpose}
                  </span>
                )}
              </div>
            ))}
          </div>
        </div>
      )}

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

      {questions.length > 0 && (
        <div className="rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-[#172338]">
          <div className="mb-3 flex items-center gap-2">
            <MessageSquareCode size={18} className="text-[#2878C8]" />
            <h3 className="text-sm font-semibold text-[#172B3A] dark:text-white">
              AI Insights & Interview Q&A
            </h3>
          </div>
          <div className="space-y-3">
            {questions.map((qa, idx) => (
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
  );
}
