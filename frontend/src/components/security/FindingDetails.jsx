import { X, FileCode2, ShieldAlert, Wrench } from "lucide-react";

const BADGE_STYLES = {
  CRITICAL: "bg-red-500/15 text-red-600 dark:text-red-400",
  HIGH: "bg-orange-500/15 text-orange-600 dark:text-orange-400",
  MEDIUM: "bg-amber-500/15 text-amber-600 dark:text-amber-400",
  LOW: "bg-blue-500/15 text-blue-600 dark:text-blue-400"
};

export default function FindingDetails({ finding, onClose }) {
  if (!finding) return null;

  const sev = (finding.severity || "LOW").toUpperCase();

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-end bg-slate-950/50 backdrop-blur-xs">
      <div className="flex h-full w-full max-w-lg flex-col border-l border-slate-200 bg-white p-6 shadow-2xl dark:border-slate-800 dark:bg-[#0F172A]">
        <div className="flex items-start justify-between gap-4 border-b border-slate-200 pb-4 dark:border-slate-800">
          <div>
            <div className="flex items-center gap-2">
              <span className={`rounded-lg px-2.5 py-0.5 text-xs font-bold ${BADGE_STYLES[sev] || BADGE_STYLES.LOW}`}>
                {sev}
              </span>
              <span className="rounded-lg bg-slate-100 px-2.5 py-0.5 text-xs font-medium text-slate-600 dark:bg-slate-800 dark:text-slate-300">
                {finding.category}
              </span>
              {finding.advisoryId && (
                <span className="rounded-lg bg-blue-500/10 px-2.5 py-0.5 text-xs font-mono text-blue-600 dark:text-blue-400">
                  {finding.advisoryId}
                </span>
              )}
            </div>
            <h3 className="mt-2 text-lg font-bold text-[#172B3A] dark:text-white">
              {finding.title}
            </h3>
          </div>

          <button
            type="button"
            onClick={onClose}
            className="rounded-lg p-1.5 text-slate-400 hover:bg-slate-100 dark:hover:bg-slate-800"
          >
            <X size={18} />
          </button>
        </div>

        <div className="mt-5 flex-1 space-y-5 overflow-y-auto">
          <div className="rounded-xl border border-slate-200 bg-slate-50 p-4 dark:border-slate-800 dark:bg-[#172338]">
            <div className="flex items-center gap-2 text-xs font-semibold uppercase tracking-wider text-slate-500 dark:text-slate-400">
              <FileCode2 size={14} />
              Location
            </div>
            <p className="mt-1.5 font-mono text-sm text-[#172B3A] dark:text-slate-200">
              {finding.filePath || "Repository"}
              {finding.lineNumber ? ` : Line ${finding.lineNumber}` : ""}
            </p>
          </div>

          <div>
            <div className="flex items-center gap-2 text-xs font-semibold uppercase tracking-wider text-slate-500 dark:text-slate-400">
              <ShieldAlert size={14} />
              Issue Description
            </div>
            <p className="mt-2 text-sm leading-relaxed text-slate-700 dark:text-slate-300">
              {finding.description}
            </p>
          </div>

          <div className="rounded-xl border border-emerald-200 bg-emerald-50/70 p-4 dark:border-emerald-900/40 dark:bg-emerald-950/20">
            <div className="flex items-center gap-2 text-xs font-semibold uppercase tracking-wider text-emerald-700 dark:text-emerald-400">
              <Wrench size={14} />
              Recommended Remediation
            </div>
            <p className="mt-2 text-sm leading-relaxed text-emerald-900 dark:text-emerald-200">
              {finding.recommendation}
            </p>
          </div>
        </div>
      </div>
    </div>
  );
}
