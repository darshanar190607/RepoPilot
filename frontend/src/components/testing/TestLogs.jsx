export default function TestLogs({ logs }) {
  return (
    <div className="rounded-2xl border border-slate-200 bg-[#0F172A] p-5 text-slate-200 dark:border-slate-800">
      <div className="mb-3 flex items-center justify-between">
        <h3 className="text-sm font-semibold text-white">Isolated Container Execution Logs</h3>
        <span className="rounded-lg bg-slate-800 px-2.5 py-1 font-mono text-[11px] text-slate-300">
          --network=none
        </span>
      </div>
      <pre className="max-h-96 overflow-auto whitespace-pre-wrap rounded-xl bg-slate-950/70 p-4 font-mono text-xs leading-relaxed text-slate-300">
        {logs || "No execution logs available for this run."}
      </pre>
    </div>
  );
}
