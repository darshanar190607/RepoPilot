import { Award } from "lucide-react";

export default function ScoreCard({ score, label = "Repository Score" }) {
  if (typeof score !== "number") return null;

  const badgeColor =
    score >= 80
      ? "text-[#35A58A] bg-emerald-50 dark:bg-emerald-950/50"
      : score >= 60
      ? "text-amber-600 bg-amber-50 dark:bg-amber-950/50"
      : "text-rose-600 bg-rose-50 dark:bg-rose-950/50";

  return (
    <div className="flex items-center justify-between rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-[#172338]">
      <div className="flex items-center gap-3">
        <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-blue-50 text-[#2878C8] dark:bg-blue-950/60 dark:text-blue-400">
          <Award size={22} />
        </div>
        <div>
          <p className="text-xs font-medium text-[#64748B] dark:text-slate-400">
            {label}
          </p>
          <p className="text-2xl font-bold text-[#172B3A] dark:text-white">
            {score} / 100
          </p>
        </div>
      </div>

      <span className={`rounded-full px-3 py-1 text-xs font-semibold ${badgeColor}`}>
        {score >= 80 ? "Strong" : score >= 60 ? "Moderate" : "Needs Attention"}
      </span>
    </div>
  );
}
