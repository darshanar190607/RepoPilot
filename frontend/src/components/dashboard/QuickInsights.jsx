import { Lightbulb, ArrowRight } from "lucide-react";
import { useNavigate } from "react-router-dom";

function getTopTechnologies(history = []) {
  const freq = new Map();
  history.forEach((item) => {
    const stack = item.result?.techStack;
    if (!stack) return;
    const all = [
      ...(stack.frontend || []),
      ...(stack.backend || []),
      ...(stack.database || [])
    ];
    all.forEach((tech) => freq.set(tech, (freq.get(tech) || 0) + 1));
  });

  return Array.from(freq.entries())
    .sort((a, b) => b[1] - a[1])
    .slice(0, 3)
    .map(([name]) => name);
}

function QuickInsights({ history = [] }) {
  const navigate = useNavigate();
  const topTechs = getTopTechnologies(history);

  const message =
    topTechs.length > 0
      ? `Most detected technologies across your ${history.length} analyzed repositories: ${topTechs.join(", ")}.`
      : "Analyze your first GitHub repository to unlock AI-powered stack and architecture insights.";

  return (
    <section className="flex flex-col justify-between gap-4 rounded-2xl border border-slate-200 bg-white p-5 sm:flex-row sm:items-center dark:border-slate-800 dark:bg-[#172338]">
      <div className="flex items-center gap-3">
        <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-amber-50 text-amber-500 dark:bg-amber-950/50 dark:text-amber-400">
          <Lightbulb size={20} />
        </div>

        <div>
          <p className="text-sm font-semibold text-[#172B3A] dark:text-white">
            Quick Insights
          </p>
          <p className="text-xs text-[#64748B] dark:text-slate-400">
            {message}
          </p>
        </div>
      </div>

      <button
        onClick={() => navigate("/architecture")}
        className="inline-flex shrink-0 items-center gap-1.5 rounded-xl border border-slate-200 px-4 py-2 text-xs font-semibold text-[#172B3A] transition hover:bg-slate-50 dark:border-slate-700 dark:text-slate-200 dark:hover:bg-slate-800"
      >
        Explore More
        <ArrowRight size={14} />
      </button>
    </section>
  );
}

export default QuickInsights;
