import { ArrowLeft, Cpu, FolderGit2, GitBranch } from "lucide-react";
import { useNavigate } from "react-router-dom";

export default function RepositoryHeader({
  owner,
  repo,
  branch,
  onBranchChange,
  frameworkInfo
}) {
  const navigate = useNavigate();

  return (
    <div className="flex flex-wrap items-center justify-between gap-4 rounded-2xl border border-slate-200 bg-white px-5 py-4 dark:border-slate-800 dark:bg-[#172338]">
      <div className="flex items-center gap-3">
        <button
          type="button"
          onClick={() => navigate("/analyze")}
          aria-label="Back to Analyze"
          className="rounded-xl border border-slate-200 p-2 text-[#64748B] transition hover:bg-slate-50 dark:border-slate-700 dark:text-slate-300 dark:hover:bg-slate-800"
        >
          <ArrowLeft size={16} />
        </button>

        <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-[#173B57] text-white dark:bg-[#111C30]">
          <FolderGit2 size={19} />
        </div>

        <div>
          <h1 className="text-base font-bold text-[#172B3A] sm:text-lg dark:text-white">
            {owner} / {repo}
          </h1>
          <p className="text-xs text-[#64748B] dark:text-slate-400">
            Interactive Repository Workspace
          </p>
        </div>
      </div>

      <div className="flex flex-wrap items-center gap-3">
        {frameworkInfo && (
          <div className="inline-flex items-center gap-1.5 rounded-xl bg-blue-50 px-3 py-1.5 text-xs font-semibold text-[#2878C8] dark:bg-blue-950/60 dark:text-blue-300">
            <Cpu size={14} />
            <span>{frameworkInfo.framework}</span>
            {frameworkInfo.previewEnabled && (
              <span className="rounded-full bg-[#35A58A]/20 px-2 py-0.5 text-[10px] text-[#35A58A]">
                Preview Ready
              </span>
            )}
          </div>
        )}

        <div className="flex items-center gap-2 rounded-xl border border-slate-200 bg-[#F4F7FA] px-3 py-1.5 dark:border-slate-700 dark:bg-[#111C30]">
          <GitBranch size={14} className="text-[#2878C8]" />
          <input
            type="text"
            value={branch}
            onChange={(e) => onBranchChange(e.target.value)}
            aria-label="Repository branch"
            className="w-24 bg-transparent text-xs font-semibold text-[#172B3A] outline-none dark:text-white"
          />
        </div>
      </div>
    </div>
  );
}
