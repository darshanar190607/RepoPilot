import {
  Monitor,
  Tablet,
  Smartphone,
  RefreshCw,
  Square,
  Play,
  ExternalLink,
  Globe
} from "lucide-react";

const devices = [
  { id: "desktop", label: "Desktop", icon: Monitor },
  { id: "tablet", label: "Tablet", icon: Tablet },
  { id: "mobile", label: "Mobile", icon: Smartphone }
];

function PreviewToolbar({
  previewUrl,
  device,
  onDeviceChange,
  isRunning,
  onRefresh,
  onToggleRun,
  onOpenNewTab
}) {
  return (
    <div className="flex flex-wrap items-center justify-between gap-3 border-b border-slate-200 bg-white px-4 py-3 dark:border-slate-800 dark:bg-[#172338]">
      <div className="flex items-center gap-3">
        <div className="flex items-center gap-2 rounded-full bg-slate-100 px-3 py-1 text-xs font-semibold dark:bg-[#111C30]">
          <span
            className={`h-2 w-2 rounded-full ${
              isRunning ? "animate-pulse bg-[#35A58A]" : "bg-slate-400"
            }`}
          />
          <span className={isRunning ? "text-[#35A58A]" : "text-[#64748B]"}>
            {isRunning ? "Running" : "Stopped"}
          </span>
        </div>

        <div className="hidden items-center gap-2 rounded-xl border border-slate-200 bg-[#F4F7FA] px-3 py-1.5 text-xs text-[#64748B] sm:flex dark:border-slate-700 dark:bg-[#111C30] dark:text-slate-300">
          <Globe size={14} className="text-[#2878C8]" />
          <span className="max-w-xs truncate font-mono">{previewUrl}</span>
        </div>
      </div>

      <div className="flex flex-wrap items-center gap-2">
        <div className="flex items-center rounded-xl border border-slate-200 bg-[#F4F7FA] p-1 dark:border-slate-700 dark:bg-[#111C30]">
          {devices.map((item) => {
            const Icon = item.icon;
            const active = device === item.id;

            return (
              <button
                key={item.id}
                type="button"
                onClick={() => onDeviceChange(item.id)}
                title={item.label}
                aria-label={`Switch to ${item.label} view`}
                className={`flex items-center gap-1.5 rounded-lg px-2.5 py-1.5 text-xs font-medium transition ${
                  active
                    ? "bg-[#2878C8] text-white shadow-xs"
                    : "text-[#64748B] hover:text-[#172B3A] dark:text-slate-400 dark:hover:text-white"
                }`}
              >
                <Icon size={15} />
                <span className="hidden md:inline">{item.label}</span>
              </button>
            );
          })}
        </div>

        <button
          type="button"
          onClick={onRefresh}
          disabled={!isRunning}
          title="Refresh preview"
          aria-label="Refresh preview"
          className="inline-flex items-center gap-1.5 rounded-xl border border-slate-200 px-3 py-2 text-xs font-medium text-[#172B3A] transition hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-50 dark:border-slate-700 dark:text-slate-200 dark:hover:bg-slate-800"
        >
          <RefreshCw size={14} />
          <span className="hidden sm:inline">Refresh</span>
        </button>

        <button
          type="button"
          onClick={onOpenNewTab}
          disabled={!isRunning}
          title="Open in new tab"
          aria-label="Open in new tab"
          className="inline-flex items-center gap-1.5 rounded-xl border border-slate-200 px-3 py-2 text-xs font-medium text-[#172B3A] transition hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-50 dark:border-slate-700 dark:text-slate-200 dark:hover:bg-slate-800"
        >
          <ExternalLink size={14} />
          <span className="hidden sm:inline">Open</span>
        </button>

        <button
          type="button"
          onClick={onToggleRun}
          className={`inline-flex items-center gap-1.5 rounded-xl px-3.5 py-2 text-xs font-semibold text-white transition ${
            isRunning
              ? "bg-rose-600 hover:bg-rose-700"
              : "bg-[#35A58A] hover:bg-[#2c8c75]"
          }`}
        >
          {isRunning ? (
            <>
              <Square size={13} />
              Stop
            </>
          ) : (
            <>
              <Play size={13} />
              Start
            </>
          )}
        </button>
      </div>
    </div>
  );
}

export default PreviewToolbar;
