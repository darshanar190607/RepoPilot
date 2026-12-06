import { CheckCircle2, Download, Network, FolderOpen } from "lucide-react";
import { useNavigate } from "react-router-dom";

function parseOwnerRepo(url = "") {
  const match = url.match(/github\.com\/([^/]+)\/([^/]+?)(?:\.git)?\/?$/i);
  return match ? { owner: match[1], repo: match[2] } : null;
}

export default function AnalysisHeader({ repoUrl, result, onDownload }) {
  const navigate = useNavigate();
  const coords = parseOwnerRepo(repoUrl);

  return (
    <div className="flex flex-wrap items-center justify-between gap-4 rounded-2xl border border-emerald-200 bg-white p-6 dark:border-emerald-900/50 dark:bg-[#172338]">
      <div className="flex items-center gap-2.5">
        <CheckCircle2 size={22} className="text-[#35A58A]" />
        <div>
          <h2 className="text-lg font-bold text-[#172B3A] dark:text-white">
            Analysis Completed
          </h2>
          {repoUrl && (
            <p className="text-xs text-[#64748B] dark:text-slate-400">
              {repoUrl}
            </p>
          )}
        </div>
      </div>

      <div className="flex flex-wrap items-center gap-2">
        <button
          type="button"
          onClick={onDownload}
          className="inline-flex items-center gap-1.5 rounded-xl border border-slate-200 px-3.5 py-2 text-xs font-semibold text-[#172B3A] transition hover:bg-slate-50 dark:border-slate-700 dark:text-slate-200 dark:hover:bg-slate-800"
        >
          <Download size={14} />
          Download Report
        </button>

        <button
          type="button"
          onClick={() => navigate("/architecture", { state: { result, repoUrl } })}
          className="inline-flex items-center gap-1.5 rounded-xl bg-[#2878C8] px-3.5 py-2 text-xs font-semibold text-white transition hover:bg-[#1f65ac]"
        >
          <Network size={14} />
          View Architecture
        </button>

        {coords && (
          <button
            type="button"
            onClick={() => navigate(`/workspace/${coords.owner}/${coords.repo}`)}
            className="inline-flex items-center gap-1.5 rounded-xl bg-[#173B57] px-3.5 py-2 text-xs font-semibold text-white transition hover:bg-[#112c42]"
          >
            <FolderOpen size={14} />
            Open Workspace
          </button>
        )}
      </div>
    </div>
  );
}
