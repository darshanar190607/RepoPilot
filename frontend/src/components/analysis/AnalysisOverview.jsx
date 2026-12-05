import { CheckCircle2 } from "lucide-react";

export default function AnalysisOverview({ result }) {
  if (!result) return null;

  return (
    <div className="rounded-2xl border border-slate-200 bg-white p-6 dark:border-slate-800 dark:bg-[#172338]">
      {result.projectOverview && (
        <div>
          <h3 className="mb-1.5 text-xs font-semibold uppercase tracking-wider text-[#64748B] dark:text-slate-400">
            Code Understanding & Overview
          </h3>
          <p className="text-sm leading-relaxed text-[#172B3A] dark:text-slate-200">
            {result.projectOverview}
          </p>
        </div>
      )}

      {result.problemStatement && (
        <p className="mt-3 text-xs leading-relaxed text-[#64748B] dark:text-slate-400">
          <span className="font-semibold text-[#173B57] dark:text-slate-300">
            Problem Statement:{" "}
          </span>
          {result.problemStatement}
        </p>
      )}

      {Array.isArray(result.keyFeatures) && result.keyFeatures.length > 0 && (
        <div className="mt-4">
          <h3 className="mb-2 text-xs font-semibold uppercase tracking-wider text-[#64748B] dark:text-slate-400">
            Key Features
          </h3>
          <ul className="grid gap-2 sm:grid-cols-2">
            {result.keyFeatures.map((feature, idx) => (
              <li
                key={`${feature}-${idx}`}
                className="flex items-start gap-2 rounded-xl bg-[#F4F7FA] px-3 py-2 text-xs text-[#172B3A] dark:bg-[#111C30] dark:text-slate-200"
              >
                <CheckCircle2
                  size={14}
                  className="mt-0.5 shrink-0 text-[#35A58A]"
                />
                <span>{feature}</span>
              </li>
            ))}
          </ul>
        </div>
      )}
    </div>
  );
}
