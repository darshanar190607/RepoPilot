import { AlertTriangle } from "lucide-react";

const SEVERITY_STYLES = {
  CRITICAL: "bg-rose-100 text-rose-700 dark:bg-rose-950/60 dark:text-rose-300",
  HIGH: "bg-orange-100 text-orange-700 dark:bg-orange-950/60 dark:text-orange-300",
  MEDIUM: "bg-amber-100 text-amber-700 dark:bg-amber-950/60 dark:text-amber-300",
  LOW: "bg-blue-100 text-[#2878C8] dark:bg-blue-950/60 dark:text-blue-300"
};

export default function FindingCard({ finding }) {
  if (!finding) return null;
  const severity = (finding.severity || "LOW").toUpperCase();
  const badgeStyle = SEVERITY_STYLES[severity] || SEVERITY_STYLES.LOW;

  return (
    <div className="rounded-xl border border-slate-200 bg-[#F4F7FA]/60 p-4 dark:border-slate-800 dark:bg-[#111C30]">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <div className="flex items-center gap-2">
          <AlertTriangle size={15} className="text-amber-500" />
          <h4 className="text-xs font-bold text-[#172B3A] dark:text-white">
            {finding.title}
          </h4>
        </div>
        <span className={`rounded-full px-2.5 py-0.5 text-[10px] font-bold ${badgeStyle}`}>
          {severity}
        </span>
      </div>

      {finding.description && (
        <p className="mt-1.5 text-xs text-[#64748B] dark:text-slate-400">
          {finding.description}
        </p>
      )}

      {finding.recommendation && (
        <p className="mt-2 text-xs font-medium text-[#173B57] dark:text-blue-300">
          Recommendation: {finding.recommendation}
        </p>
      )}
    </div>
  );
}
