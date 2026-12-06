import { ChevronRight, GitBranch } from "lucide-react";
import { useNavigate } from "react-router-dom";

function RecentAnalyses({ items = [] }) {
  const navigate = useNavigate();

  const recentItems =
    items.length > 0
      ? items.slice(0, 3).map((item) => ({
          id: item.id,
          name: item.repoName || item.repoUrl,
          description:
            item.result?.projectOverview || "AI-analyzed GitHub repository",
          status: item.status || "Completed",
          result: item.result,
          repoUrl: item.repoUrl
        }))
      : [
          {
            id: "demo-1",
            name: "facebook/react",
            description: "A JavaScript library for building user interfaces",
            status: "Completed"
          },
          {
            id: "demo-2",
            name: "spring-projects/spring-boot",
            description: "Powerful framework for building Java apps",
            status: "Completed"
          },
          {
            id: "demo-3",
            name: "microsoft/vscode",
            description: "Visual Studio Code editor",
            status: "Completed"
          }
        ];

  return (
    <div className="rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-[#172338]">
      <div className="mb-4 flex items-center justify-between">
        <h3 className="text-base font-semibold text-[#172B3A] dark:text-white">
          Recent Analyses
        </h3>

        <button
          onClick={() => navigate("/history")}
          className="inline-flex items-center gap-1 rounded-lg border border-slate-200 px-3 py-1.5 text-xs font-medium text-[#172B3A] transition hover:bg-slate-50 dark:border-slate-700 dark:text-slate-300 dark:hover:bg-slate-800"
        >
          View All
          <ChevronRight size={14} />
        </button>
      </div>

      <div className="space-y-3">
        {recentItems.map((repo) => (
          <div
            key={repo.id}
            onClick={() =>
              repo.result
                ? navigate(`/architecture?id=${repo.id}`, {
                    state: { result: repo.result, repoUrl: repo.repoUrl }
                  })
                : navigate("/analyze")
            }
            className="flex cursor-pointer items-center justify-between gap-3 rounded-xl border border-slate-100 bg-[#F4F7FA]/60 p-3 transition hover:border-[#2878C8]/40 dark:border-slate-800 dark:bg-[#111C30] dark:hover:border-blue-500/40"
          >
            <div className="flex min-w-0 items-center gap-3">
              <div className="flex h-9 w-9 shrink-0 items-center justify-center rounded-lg bg-blue-50 text-[#2878C8] dark:bg-blue-950/60 dark:text-blue-400">
                <GitBranch size={18} />
              </div>

              <div className="min-w-0">
                <p className="truncate text-sm font-semibold text-[#172B3A] dark:text-white">
                  {repo.name}
                </p>
                <p className="truncate text-xs text-[#64748B] dark:text-slate-400">
                  {repo.description}
                </p>
              </div>
            </div>

            <span className="shrink-0 rounded-full bg-emerald-50 px-2.5 py-1 text-xs font-medium text-[#35A58A] dark:bg-emerald-950/60 dark:text-emerald-300">
              {repo.status}
            </span>
          </div>
        ))}
      </div>
    </div>
  );
}

export default RecentAnalyses;
