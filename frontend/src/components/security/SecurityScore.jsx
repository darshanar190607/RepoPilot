import { ShieldCheck, ShieldAlert } from "lucide-react";

export default function SecurityScore({ score = 0, totalFindings = 0 }) {
  const level =
    score >= 70
      ? { label: "High Risk", color: "text-red-500", bar: "bg-red-500", Icon: ShieldAlert }
      : score >= 35
      ? { label: "Moderate Risk", color: "text-amber-500", bar: "bg-amber-500", Icon: ShieldAlert }
      : { label: "Low Risk", color: "text-emerald-500", bar: "bg-emerald-500", Icon: ShieldCheck };

  const { Icon } = level;

  return (
    <div className="flex flex-col justify-between rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-[#172338]">
      <div className="flex items-center justify-between">
        <div>
          <h3 className="text-sm font-semibold text-[#172B3A] dark:text-white">
            Weighted Risk Score
          </h3>
          <p className="mt-0.5 text-xs text-slate-500 dark:text-slate-400">
            {totalFindings} total findings across dependencies, secrets &amp; config
          </p>
        </div>
        <Icon className={level.color} size={26} />
      </div>

      <div className="my-5 flex items-baseline gap-2">
        <span className="text-4xl font-extrabold text-[#172B3A] dark:text-white">
          {score}
        </span>
        <span className="text-sm text-slate-400">/ 100</span>
        <span className={`ml-auto text-xs font-semibold ${level.color}`}>
          {level.label}
        </span>
      </div>

      <div>
        <div className="h-2.5 w-full overflow-hidden rounded-full bg-slate-100 dark:bg-slate-800">
          <div
            className={`h-full rounded-full transition-all ${level.bar}`}
            style={{ width: `${Math.min(100, Math.max(0, score))}%` }}
          />
        </div>
        <p className="mt-2 text-[11px] text-slate-400">
          Weighted finding score (Critical=10, High=7, Medium=4, Low=1), not a CVSS score.
        </p>
      </div>
    </div>
  );
}
