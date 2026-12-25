import { Sparkles, FileWarning, Wrench } from "lucide-react";

export default function AIExplanation({ explanation }) {
  if (!explanation) {
    return (
      <div className="rounded-2xl border border-slate-200 bg-white p-8 text-center text-sm text-slate-500 dark:border-slate-800 dark:bg-[#172338] dark:text-slate-400">
        No AI failure explanation needed — all tests passed or no failure logs were captured.
      </div>
    );
  }

  return (
    <div className="space-y-4 rounded-2xl border border-purple-200 bg-white p-6 dark:border-purple-900/40 dark:bg-[#172338]">
      <div className="flex items-center gap-2 text-purple-600 dark:text-purple-400">
        <Sparkles size={20} />
        <h3 className="text-base font-bold">AI Failure Root Cause Analysis</h3>
      </div>

      <p className="text-sm leading-relaxed text-slate-700 dark:text-slate-200">
        {explanation.summary}
      </p>

      <div className="grid gap-4 md:grid-cols-2">
        <div className="rounded-xl border border-slate-200 bg-slate-50 p-4 dark:border-slate-800 dark:bg-[#0F172A]/60">
          <div className="flex items-center gap-2 text-xs font-semibold uppercase tracking-wider text-slate-500 dark:text-slate-400">
            <FileWarning size={14} />
            Suspected File &amp; Root Cause
          </div>
          <p className="mt-1.5 font-mono text-xs text-[#2878C8]">{explanation.suspectedFile}</p>
          <p className="mt-2 text-sm text-slate-700 dark:text-slate-300">{explanation.rootCause}</p>
        </div>

        <div className="rounded-xl border border-emerald-200 bg-emerald-50/60 p-4 dark:border-emerald-900/40 dark:bg-emerald-950/20">
          <div className="flex items-center gap-2 text-xs font-semibold uppercase tracking-wider text-emerald-700 dark:text-emerald-400">
            <Wrench size={14} />
            Suggested Fix
          </div>
          <p className="mt-2 text-sm text-emerald-900 dark:text-emerald-200">
            {explanation.suggestedFix}
          </p>
        </div>
      </div>

      {explanation.nextSteps?.length > 0 && (
        <div>
          <p className="text-xs font-semibold uppercase tracking-wider text-slate-500 dark:text-slate-400">
            Recommended Next Steps
          </p>
          <ul className="mt-2 space-y-1 text-sm text-slate-700 dark:text-slate-300">
            {explanation.nextSteps.map((step, i) => (
              <li key={i}>• {step}</li>
            ))}
          </ul>
        </div>
      )}
    </div>
  );
}
