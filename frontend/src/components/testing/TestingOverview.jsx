import { CheckCircle2, XCircle, SkipForward, Timer } from "lucide-react";

export default function TestingOverview({ run }) {
  if (!run) return null;

  const cards = [
    {
      label: "Total Tests",
      value: run.totalTests ?? 0,
      sub: `${run.framework} (${run.language})`,
      icon: Timer,
      badge: "bg-blue-500/15 text-blue-600 dark:text-blue-400"
    },
    {
      label: "Passed",
      value: run.passedTests ?? 0,
      sub: "Successful cases",
      icon: CheckCircle2,
      badge: "bg-emerald-500/15 text-emerald-600 dark:text-emerald-400"
    },
    {
      label: "Failed",
      value: run.failedTests ?? 0,
      sub: "Needs attention",
      icon: XCircle,
      badge: "bg-red-500/15 text-red-600 dark:text-red-400"
    },
    {
      label: "Skipped",
      value: run.skippedTests ?? 0,
      sub: `Duration: ${((run.durationMs || 0) / 1000).toFixed(2)}s`,
      icon: SkipForward,
      badge: "bg-amber-500/15 text-amber-600 dark:text-amber-400"
    }
  ];

  return (
    <div className="grid grid-cols-2 gap-4 lg:grid-cols-4">
      {cards.map(({ label, value, sub, icon: Icon, badge }) => (
        <div
          key={label}
          className="rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-[#172338]"
        >
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold uppercase tracking-wider text-slate-500 dark:text-slate-400">
              {label}
            </span>
            <span className={`rounded-xl p-2 ${badge}`}>
              <Icon size={18} />
            </span>
          </div>
          <p className="mt-3 text-3xl font-bold text-[#172B3A] dark:text-white">{value}</p>
          <p className="mt-1 text-xs text-slate-500 dark:text-slate-400">{sub}</p>
        </div>
      ))}
    </div>
  );
}
