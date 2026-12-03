import { useEffect, useState } from "react";
import { useLocation } from "react-router-dom";
import {
  FileCode2,
  Download,
  ArrowDown,
  Database,
  Server,
  Monitor,
  Container,
  Globe,
  Layers
} from "lucide-react";
import { getAnalysisHistory } from "../services/repositoryService";

const TABS = ["Overview", "API Endpoints", "Components", "Data Flow"];

function Architecture() {
  const location = useLocation();
  const [activeTab, setActiveTab] = useState("Overview");
  const [analysis, setAnalysis] = useState(location.state?.result || null);
  const [repoLabel, setRepoLabel] = useState(
    location.state?.repoUrl || "Repository Architecture"
  );

  useEffect(() => {
    if (location.state?.result) {
      setAnalysis(location.state.result);
      if (location.state.repoUrl) setRepoLabel(location.state.repoUrl);
      return;
    }
    let active = true;
    getAnalysisHistory()
      .then((items) => {
        if (active && Array.isArray(items) && items.length > 0) {
          const latest = items.find((i) => i.result) || items[0];
          if (latest?.result) {
            setAnalysis(latest.result);
            setRepoLabel(latest.repoName || latest.repoUrl);
          }
        }
      })
      .catch(() => {});
    return () => {
      active = false;
    };
  }, [location.state]);

  const handleExportDiagram = () => {
    const content =
      analysis?.mermaidDiagram ||
      "graph TD\n  A[Frontend] --> B[Spring Boot API]\n  B --> C[Database]";
    const blob = new Blob([content], { type: "text/plain;charset=utf-8" });
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = "repomind-architecture.mmd";
    a.click();
    URL.revokeObjectURL(url);
  };

  const importantFiles = analysis?.importantFiles || [
    "src/components/dashboard/",
    "src/pages/Dashboard.jsx",
    "src/pages/Analyze.jsx",
    "src/services/api.js"
  ];
  const components = analysis?.architecture?.components || [];
  const dataFlow = analysis?.architecture?.dataFlow || [];
  const endpoints = analysis?.apiEndpoints || [];

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-3xl font-bold text-[#172B3A] dark:text-white">
            Project Architecture
          </h1>
          <p className="mt-1 text-sm text-[#64748B] dark:text-slate-400">
            {repoLabel}
            {analysis?.architecture?.architectureType
              ? ` • ${analysis.architecture.architectureType}`
              : ""}
          </p>
        </div>

        <button
          type="button"
          onClick={handleExportDiagram}
          className="inline-flex items-center gap-2 rounded-xl border border-slate-200 bg-white px-4 py-2 text-xs font-semibold text-[#172B3A] transition hover:bg-slate-50 dark:border-slate-700 dark:bg-[#172338] dark:text-slate-200 dark:hover:bg-slate-800"
        >
          <Download size={14} />
          Export Diagram
        </button>
      </div>

      {/* Tabs */}
      <div className="flex flex-wrap gap-2 border-b border-slate-200 pb-3 dark:border-slate-800">
        {TABS.map((tab) => (
          <button
            key={tab}
            type="button"
            onClick={() => setActiveTab(tab)}
            className={`rounded-xl px-4 py-2 text-xs font-semibold transition ${
              activeTab === tab
                ? "bg-[#2878C8] text-white shadow-xs"
                : "text-[#64748B] hover:bg-slate-100 hover:text-[#172B3A] dark:text-slate-400 dark:hover:bg-slate-800 dark:hover:text-white"
            }`}
          >
            {tab}
          </button>
        ))}
      </div>

      <div className="grid gap-5 lg:grid-cols-12">
        {/* Left Key Files */}
        <div className="rounded-2xl border border-slate-200 bg-white p-5 lg:col-span-4 dark:border-slate-800 dark:bg-[#172338]">
          <h3 className="mb-4 text-sm font-semibold text-[#172B3A] dark:text-white">
            Key Repository Files
          </h3>

          <div className="space-y-2 text-xs">
            {importantFiles.map((file) => (
              <div
                key={file}
                className="flex items-center gap-2 rounded-lg bg-[#F4F7FA] px-3 py-2 font-mono text-[#173B57] dark:bg-[#111C30] dark:text-slate-300"
              >
                <FileCode2 size={14} className="shrink-0 text-[#2878C8]" />
                <span className="truncate">{file}</span>
              </div>
            ))}
          </div>
        </div>

        {/* Right Panel */}
        <div className="rounded-2xl border border-slate-200 bg-white p-6 lg:col-span-8 dark:border-slate-800 dark:bg-[#172338]">
          {activeTab === "Overview" && (
            <div className="flex flex-col items-center space-y-5">
              {analysis?.architecture?.explanation && (
                <p className="w-full text-sm leading-relaxed text-[#64748B] dark:text-slate-300">
                  {analysis.architecture.explanation}
                </p>
              )}

              <div className="flex w-full max-w-xl flex-col items-center gap-3">
                <div className="flex w-64 items-center justify-center gap-2.5 rounded-2xl border border-blue-200 bg-blue-50 px-5 py-3.5 text-center shadow-xs dark:border-blue-800/60 dark:bg-blue-950/50">
                  <Monitor size={18} className="text-[#2878C8]" />
                  <div>
                    <p className="text-sm font-bold text-[#172B3A] dark:text-white">
                      Frontend Client
                    </p>
                    <p className="text-[11px] text-[#64748B] dark:text-slate-400">
                      {analysis?.techStack?.frontend?.join(", ") || "React + Vite"}
                    </p>
                  </div>
                </div>

                <ArrowDown size={20} className="text-[#2878C8]" />

                <div className="flex w-64 items-center justify-center gap-2.5 rounded-2xl border border-emerald-200 bg-emerald-50 px-5 py-3.5 text-center shadow-xs dark:border-emerald-800/60 dark:bg-emerald-950/40">
                  <Server size={18} className="text-[#35A58A]" />
                  <div>
                    <p className="text-sm font-bold text-[#172B3A] dark:text-white">
                      Backend / API Layer
                    </p>
                    <p className="text-[11px] text-[#64748B] dark:text-slate-400">
                      {analysis?.techStack?.backend?.join(", ") || "Spring Boot REST"}
                    </p>
                  </div>
                </div>

                <ArrowDown size={20} className="text-[#2878C8]" />

                <div className="grid w-full gap-3 sm:grid-cols-3">
                  <div className="flex flex-col items-center rounded-2xl border border-slate-200 bg-[#F4F7FA] p-4 text-center dark:border-slate-700 dark:bg-[#111C30]">
                    <Database size={18} className="mb-1.5 text-[#2878C8]" />
                    <p className="text-xs font-bold text-[#172B3A] dark:text-white">
                      Database
                    </p>
                    <p className="text-[11px] text-[#64748B] dark:text-slate-400">
                      {analysis?.techStack?.database?.join(", ") || "MySQL / Postgres"}
                    </p>
                  </div>

                  <div className="flex flex-col items-center rounded-2xl border border-slate-200 bg-[#F4F7FA] p-4 text-center dark:border-slate-700 dark:bg-[#111C30]">
                    <Container size={18} className="mb-1.5 text-[#35A58A]" />
                    <p className="text-xs font-bold text-[#172B3A] dark:text-white">
                      DevOps / Runtime
                    </p>
                    <p className="text-[11px] text-[#64748B] dark:text-slate-400">
                      {analysis?.techStack?.devops?.join(", ") || "Docker Containers"}
                    </p>
                  </div>

                  <div className="flex flex-col items-center rounded-2xl border border-slate-200 bg-[#F4F7FA] p-4 text-center dark:border-slate-700 dark:bg-[#111C30]">
                    <Globe size={18} className="mb-1.5 text-amber-500" />
                    <p className="text-xs font-bold text-[#172B3A] dark:text-white">
                      Cloud & AI
                    </p>
                    <p className="text-[11px] text-[#64748B] dark:text-slate-400">
                      {analysis?.techStack?.cloud?.join(", ") || "Cloudflare Workers AI"}
                    </p>
                  </div>
                </div>
              </div>

              {analysis?.mermaidDiagram && (
                <div className="w-full rounded-xl border border-slate-200 bg-[#F4F7FA] p-4 dark:border-slate-700 dark:bg-[#111C30]">
                  <p className="mb-2 text-xs font-semibold text-[#172B3A] dark:text-white">
                    Mermaid Architecture Definition
                  </p>
                  <pre className="overflow-x-auto text-[11px] text-[#173B57] dark:text-blue-300">
                    {analysis.mermaidDiagram}
                  </pre>
                </div>
              )}
            </div>
          )}

          {activeTab === "API Endpoints" && (
            <div className="space-y-3">
              {endpoints.length === 0 ? (
                <p className="text-xs text-[#64748B] dark:text-slate-400">
                  Analyze a repository to inspect discovered API endpoints.
                </p>
              ) : (
                endpoints.map((ep, idx) => (
                  <div
                    key={idx}
                    className="rounded-xl border border-slate-100 bg-[#F4F7FA]/60 p-3.5 dark:border-slate-800 dark:bg-[#111C30]"
                  >
                    <div className="flex flex-wrap items-center gap-2">
                      <span className="rounded-md bg-[#2878C8] px-2 py-0.5 text-[10px] font-bold text-white">
                        {ep.method || "GET"}
                      </span>
                      <code className="font-mono text-xs font-semibold text-[#172B3A] dark:text-white">
                        {ep.endpoint}
                      </code>
                    </div>
                    {ep.purpose && (
                      <p className="mt-1.5 text-xs text-[#64748B] dark:text-slate-400">
                        {ep.purpose}
                      </p>
                    )}
                  </div>
                ))
              )}
            </div>
          )}

          {activeTab === "Components" && (
            <div className="grid gap-3 sm:grid-cols-2">
              {components.length === 0 ? (
                <p className="text-xs text-[#64748B] dark:text-slate-400">
                  Analyze a repository to inspect architectural components.
                </p>
              ) : (
                components.map((comp) => (
                  <div
                    key={comp}
                    className="flex items-center gap-2.5 rounded-xl border border-slate-100 bg-[#F4F7FA]/60 p-3.5 text-xs font-medium text-[#172B3A] dark:border-slate-800 dark:bg-[#111C30] dark:text-slate-200"
                  >
                    <Layers size={15} className="shrink-0 text-[#2878C8]" />
                    <span>{comp}</span>
                  </div>
                ))
              )}
            </div>
          )}

          {activeTab === "Data Flow" && (
            <div className="space-y-3">
              {dataFlow.length === 0 ? (
                <p className="text-xs text-[#64748B] dark:text-slate-400">
                  Analyze a repository to inspect the request and data flow.
                </p>
              ) : (
                dataFlow.map((step, idx) => (
                  <div
                    key={idx}
                    className="flex items-start gap-3 rounded-xl border border-slate-100 bg-[#F4F7FA]/60 p-3.5 text-xs text-[#172B3A] dark:border-slate-800 dark:bg-[#111C30] dark:text-slate-200"
                  >
                    <span className="flex h-5 w-5 shrink-0 items-center justify-center rounded-full bg-[#2878C8] text-[10px] font-bold text-white">
                      {idx + 1}
                    </span>
                    <span>{step}</span>
                  </div>
                ))
              )}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}

export default Architecture;
