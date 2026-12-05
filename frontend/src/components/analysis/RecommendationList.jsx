import { Lightbulb } from "lucide-react";

export default function RecommendationList({ recommendations = [] }) {
  if (!Array.isArray(recommendations) || recommendations.length === 0) {
    return null;
  }

  return (
    <div className="rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-[#172338]">
      <div className="mb-3 flex items-center gap-2">
        <Lightbulb size={18} className="text-amber-500" />
        <h3 className="text-sm font-semibold text-[#172B3A] dark:text-white">
          AI Recommendations
        </h3>
      </div>

      <ul className="space-y-2">
        {recommendations.map((item, idx) => (
          <li
            key={idx}
            className="rounded-xl bg-[#F4F7FA] px-3.5 py-2.5 text-xs text-[#172B3A] dark:bg-[#111C30] dark:text-slate-200"
          >
            {item}
          </li>
        ))}
      </ul>
    </div>
  );
}
