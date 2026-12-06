import { Play, Square, RefreshCw, ExternalLink } from "lucide-react";

export default function PreviewToolbar({
  status,
  isLaunching,
  onRun,
  onStop,
  onRefresh,
  onOpenNewTab,
  previewUrl
}) {
  const isRunning = status === "RUNNING" || status === "BOOTING";

  return (
    <div className="flex flex-wrap items-center justify-between gap-2 border-b border-slate-200 px-4 py-2.5 dark:border-slate-800">
      <div className="flex items-center gap-2">
        <span
          className={`h-2 w-2 rounded-full ${
            status === "RUNNING"
              ? "bg-[#35A58A]"
              : status === "BOOTING"
              ? "animate-pulse bg-amber-500"
              : "bg-slate-400"
          }`}
        />
        <span className="text-xs font-semibold text-[#172B3A] dark:text-white">
          {status === "BOOTING"
            ? "Booting..."
            : status === "RUNNING"
            ? "Running"
            : "Idle"}
        </span>
      </div>

      <div className="flex items-center gap-1.5">
        {!isRunning ? (
          <button
            type="button"
            onClick={onRun}
            disabled={isLaunching}
            className="inline-flex items-center gap-1.5 rounded-lg bg-[#35A58A] px-3 py-1.5 text-xs font-semibold text-white transition hover:bg-[#2c8c75] disabled:opacity-60"
          >
            <Play size={13} />
            {isLaunching ? "Starting..." : "Run Project"}
          </button>
        ) : (
          <button
            type="button"
            onClick={onStop}
            className="inline-flex items-center gap-1.5 rounded-lg bg-rose-600 px-3 py-1.5 text-xs font-semibold text-white transition hover:bg-rose-700"
          >
            <Square size={12} />
            Stop Project
          </button>
        )}

        <button
          type="button"
          onClick={onRefresh}
          disabled={!previewUrl}
          aria-label="Refresh preview"
          className="rounded-lg border border-slate-200 p-1.5 text-[#172B3A] transition hover:bg-slate-50 disabled:opacity-40 dark:border-slate-700 dark:text-slate-200 dark:hover:bg-slate-800"
        >
          <RefreshCw size={13} />
        </button>

        <button
          type="button"
          onClick={onOpenNewTab}
          disabled={!previewUrl}
          aria-label="Open preview in new tab"
          className="rounded-lg border border-slate-200 p-1.5 text-[#172B3A] transition hover:bg-slate-50 disabled:opacity-40 dark:border-slate-700 dark:text-slate-200 dark:hover:bg-slate-800"
        >
          <ExternalLink size={13} />
        </button>
      </div>
    </div>
  );
}
