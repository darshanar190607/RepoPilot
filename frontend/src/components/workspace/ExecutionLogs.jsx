import { Terminal } from "lucide-react";

export default function ExecutionLogs({ logs = [] }) {
  return (
    <div className="border-t border-slate-200 bg-[#0F172A] p-3 text-slate-200 dark:border-slate-800">
      <div className="mb-1.5 flex items-center gap-1.5 text-[11px] font-semibold text-slate-400">
        <Terminal size={12} />
        <span>Execution Logs</span>
      </div>
      <div className="max-h-28 space-y-1 overflow-y-auto font-mono text-[11px]">
        {logs.length === 0 ? (
          <p className="text-slate-500">Click &quot;Run Project&quot; to launch an isolated Docker preview.</p>
        ) : (
          logs.map((entry, idx) => (
            <div key={idx} className="text-slate-300">
              <span className="text-slate-500">[{entry.time}]</span> {entry.message}
            </div>
          ))
        )}
      </div>
    </div>
  );
}
