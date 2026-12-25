import { ShieldAlert, AlertTriangle, AlertCircle, Info } from "lucide-react";

const CARDS = [
  {
    key: "critical",
    label: "Critical",
    icon: ShieldAlert,
    badgeClass: "bg-red-500/15 text-red-600 dark:text-red-400",
    borderClass: "border-red-200 dark:border-red-900/40"
  },
  {
    key: "high",
    label: "High",
    icon: AlertTriangle,
    badgeClass: "bg-orange-500/15 text-orange-600 dark:text-orange-400",
    borderClass: "border-orange-200 dark:border-orange-900/40"
  },
  {
    key: "medium",
    label: "Medium",
    icon: AlertCircle,
    badgeClass: "bg-amber-500/15 text-amber-600 dark:text-amber-400",
    borderClass: "border-amber-200 dark:border-amber-900/40"
  },
  {
    key: "low",
    label: "Low",
    icon: Info,
    badgeClass: "bg-blue-500/15 text-blue-600 dark:text-blue-400",
    borderClass: "border-blue-200 dark:border-blue-900/40"
  }
];

export default function SecurityOverview({ summary }) {
  const safeSummary = summary || { critical: 0, high: 0, medium: 0, low: 0 };

  return (
    <div className="grid grid-cols-2 gap-4 lg:grid-cols-4">
      {CARDS.map(({ key, label, icon: Icon, badgeClass, borderClass }) => (
        <div
          key={key}
          className={`rounded-2xl border bg-white p-5 dark:bg-[#172338] ${borderClass}`}
        >
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold uppercase tracking-wider text-slate-500 dark:text-slate-400">
              {label} Findings
            </span>
            <span className={`rounded-xl p-2 ${badgeClass}`}>
              <Icon size={18} />
            </span>
          </div>
          <p className="mt-3 text-3xl font-bold text-[#172B3A] dark:text-white">
            {safeSummary[key] ?? 0}
          </p>
        </div>
      ))}
    </div>
  );
}
