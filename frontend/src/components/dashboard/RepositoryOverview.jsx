import { ArrowRight, FolderGit2, Layers, FileCode2 } from "lucide-react";
import { useNavigate } from "react-router-dom";

function RepositoryOverview({ latestAnalysis }) {
  const navigate = useNavigate();

  const repoName =
    latestAnalysis?.repoName || latestAnalysis?.repoUrl || "No repository analyzed yet";
  const overview =
    latestAnalysis?.result?.projectOverview ||
    "Analyze a GitHub repository to view its overview, architecture, and detected technology stack.";
  const techStack = latestAnalysis?.result?.techStack;
  const tags = techStack
    ? [
        ...(techStack.frontend || []),
        ...(techStack.backend || []),
        ...(techStack.database || [])
      ].slice(0, 5)
    : [];
  const fileCount = latestAnalysis?.result?.importantFiles?.length ?? 0;
  const endpointCount = latestAnalysis?.result?.apiEndpoints?.length ?? 0;
  const archType = latestAnalysis?.result?.architecture?.architectureType || "N/A";

  return (
    <div className="flex flex-col justify-between rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-[#172338]">
      <div>
        <div className="mb-4 flex items-center justify-between gap-2">
          <h3 className="text-base font-semibold text-[#172B3A] dark:text-white">
            Repository Overview
          </h3>

          <button
            onClick={() =>
              latestAnalysis?.result
                ? navigate("/architecture", {
                    state: {
                      result: latestAnalysis.result,
                      repoUrl: latestAnalysis.repoUrl
                    }
                  })
                : navigate("/analyze")
            }
            className="inline-flex items-center gap-1.5 rounded-lg bg-[#2878C8] px-3 py-1.5 text-xs font-semibold text-white transition hover:bg-[#1f65ac]"
          >
            {latestAnalysis ? "Architecture" : "Analyze"}
            <ArrowRight size={14} />
          </button>
        </div>

        <div className="flex items-center gap-3">
          <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-[#173B57] text-white dark:bg-slate-800">
            <FolderGit2 size={20} />
          </div>
          <div className="min-w-0">
            <p className="truncate text-sm font-bold text-[#172B3A] dark:text-white">
              {repoName}
            </p>
            <p className="text-xs text-[#64748B] dark:text-slate-400">
              {latestAnalysis?.status || "Ready"}
            </p>
          </div>
        </div>

        {tags.length > 0 && (
          <div className="mt-4 flex flex-wrap gap-2">
            {tags.map((tag) => (
              <span
                key={tag}
                className="rounded-lg bg-[#F4F7FA] px-2.5 py-1 text-xs font-medium text-[#173B57] dark:bg-[#111C30] dark:text-slate-300"
              >
                {tag}
              </span>
            ))}
          </div>
        )}

        <p className="mt-4 line-clamp-3 text-xs leading-relaxed text-[#64748B] dark:text-slate-400">
          {overview}
        </p>
      </div>

      <div className="mt-5 grid grid-cols-3 gap-2 border-t border-slate-100 pt-4 dark:border-slate-800">
        <div className="flex items-center gap-1.5 text-xs text-[#172B3A] dark:text-slate-300">
          <FileCode2 size={14} className="text-[#2878C8]" />
          <span className="font-semibold">{fileCount} files</span>
        </div>
        <div className="flex items-center gap-1.5 text-xs text-[#172B3A] dark:text-slate-300">
          <Layers size={14} className="text-[#35A58A]" />
          <span className="truncate font-semibold">{endpointCount} APIs</span>
        </div>
        <div className="truncate text-right text-xs font-semibold text-[#64748B] dark:text-slate-400">
          {archType}
        </div>
      </div>
    </div>
  );
}

export default RepositoryOverview;
