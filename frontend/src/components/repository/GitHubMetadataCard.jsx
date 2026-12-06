import { useState } from "react";
import {
  GitBranch,
  FolderGit2,
  FileCode2,
  ChevronDown,
  ChevronUp,
  CheckCircle2,
  FolderOpen
} from "lucide-react";
import { useNavigate } from "react-router-dom";

export default function GitHubMetadataCard({ ingestData }) {
  const navigate = useNavigate();
  const [showFiles, setShowFiles] = useState(false);

  if (!ingestData) return null;

  const files = Array.isArray(ingestData.selectedFiles)
    ? ingestData.selectedFiles
    : [];

  return (
    <div className="mx-auto max-w-4xl rounded-2xl border border-slate-200 bg-white p-6 dark:border-slate-800 dark:bg-[#172338]">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div className="flex items-center gap-3">
          <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-[#173B57] text-white dark:bg-[#111C30]">
            <FolderGit2 size={21} />
          </div>
          <div>
            <h2 className="text-lg font-bold text-[#172B3A] dark:text-white">
              {ingestData.repository}
            </h2>
            <p className="text-xs text-[#64748B] dark:text-slate-400">
              {ingestData.owner} / {ingestData.repository}
            </p>
          </div>
        </div>

        <div className="flex flex-wrap items-center gap-2">
          <span className="inline-flex items-center gap-1.5 rounded-full bg-emerald-50 px-3 py-1 text-xs font-semibold text-[#35A58A] dark:bg-emerald-950/60 dark:text-emerald-300">
            <CheckCircle2 size={14} />
            {ingestData.status || "Ingested"}
          </span>

          {ingestData.owner && ingestData.repository && (
            <button
              type="button"
              onClick={() =>
                navigate(`/workspace/${ingestData.owner}/${ingestData.repository}`)
              }
              className="inline-flex items-center gap-1.5 rounded-xl bg-[#2878C8] px-3.5 py-1.5 text-xs font-semibold text-white transition hover:bg-[#1f65ac]"
            >
              <FolderOpen size={14} />
              Open Workspace
            </button>
          )}
        </div>
      </div>

      <div className="mt-5 grid gap-3 sm:grid-cols-3">
        <div className="rounded-xl bg-[#F4F7FA] p-3.5 dark:bg-[#111C30]">
          <p className="text-[11px] font-medium text-[#64748B] dark:text-slate-400">
            Default Branch
          </p>
          <p className="mt-1 flex items-center gap-1.5 text-sm font-bold text-[#172B3A] dark:text-white">
            <GitBranch size={14} className="text-[#2878C8]" />
            {ingestData.defaultBranch || "main"}
          </p>
        </div>

        <div className="rounded-xl bg-[#F4F7FA] p-3.5 dark:bg-[#111C30]">
          <p className="text-[11px] font-medium text-[#64748B] dark:text-slate-400">
            Total Repository Files
          </p>
          <p className="mt-1 text-sm font-bold text-[#172B3A] dark:text-white">
            {ingestData.totalFiles ?? 0}
          </p>
        </div>

        <div className="rounded-xl bg-[#F4F7FA] p-3.5 dark:bg-[#111C30]">
          <p className="text-[11px] font-medium text-[#64748B] dark:text-slate-400">
            Selected Source Files
          </p>
          <p className="mt-1 text-sm font-bold text-[#35A58A]">
            {ingestData.filteredFiles ?? files.length}
          </p>
        </div>
      </div>

      {files.length > 0 && (
        <div className="mt-4 border-t border-slate-100 pt-4 dark:border-slate-800">
          <button
            type="button"
            onClick={() => setShowFiles((prev) => !prev)}
            className="flex w-full items-center justify-between text-xs font-semibold text-[#172B3A] dark:text-slate-200"
          >
            <span>Repository File Tree ({files.length} files)</span>
            {showFiles ? <ChevronUp size={16} /> : <ChevronDown size={16} />}
          </button>

          {showFiles && (
            <div className="mt-3 max-h-60 space-y-1 overflow-y-auto rounded-xl border border-slate-200 bg-[#F4F7FA] p-3 dark:border-slate-700 dark:bg-[#111C30]">
              {files.map((filePath) => (
                <div
                  key={filePath}
                  className="flex items-center gap-2 font-mono text-xs text-[#173B57] dark:text-slate-300"
                >
                  <FileCode2 size={13} className="shrink-0 text-[#2878C8]" />
                  <span className="truncate">{filePath}</span>
                </div>
              ))}
            </div>
          )}
        </div>
      )}
    </div>
  );
}

