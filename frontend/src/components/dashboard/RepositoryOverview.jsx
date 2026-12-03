import { Star, GitFork, Calendar, ArrowRight, FolderGit2 } from "lucide-react";
import { useNavigate } from "react-router-dom";

function RepositoryOverview() {
  const navigate = useNavigate();
  const tags = ["TypeScript", "React", "JavaScript", "MIT License"];

  return (
    <div className="flex flex-col justify-between rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-[#172338]">
      <div>
        <div className="mb-4 flex items-center justify-between gap-2">
          <h3 className="text-base font-semibold text-[#172B3A] dark:text-white">
            Repository Overview
          </h3>

          <button
            onClick={() => navigate("/live-preview")}
            className="inline-flex items-center gap-1.5 rounded-lg bg-[#2878C8] px-3 py-1.5 text-xs font-semibold text-white transition hover:bg-[#1f65ac]"
          >
            Live Preview
            <ArrowRight size={14} />
          </button>
        </div>

        <div className="flex items-center gap-3">
          <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-[#173B57] text-white dark:bg-slate-800">
            <FolderGit2 size={20} />
          </div>
          <div>
            <p className="text-sm font-bold text-[#172B3A] dark:text-white">
              facebook/react
            </p>
            <p className="text-xs text-[#64748B] dark:text-slate-400">
              A JavaScript library for building user interfaces
            </p>
          </div>
        </div>

        <div className="mt-4 flex flex-wrap gap-2">
          {tags.map((tag) => (
            <span
              key={tag}
              className="rounded-lg bg-[#F4F7FA] px-2.5 py-1 text-xs font-medium text-[#173B57] dark:bg-[#111C30] dark:text-slate-300"
            >
              {tag}
            </span>
          ))}
        </div>

        <p className="mt-4 text-xs leading-relaxed text-[#64748B] dark:text-slate-400">
          React lets you build user interfaces in a declarative way, efficiently and with
          great performance across web and native platforms.
        </p>
      </div>

      <div className="mt-5 grid grid-cols-3 gap-2 border-t border-slate-100 pt-4 dark:border-slate-800">
        <div className="flex items-center gap-1.5 text-xs text-[#172B3A] dark:text-slate-300">
          <Star size={14} className="text-amber-500" />
          <span className="font-semibold">220K+</span>
        </div>
        <div className="flex items-center gap-1.5 text-xs text-[#172B3A] dark:text-slate-300">
          <GitFork size={14} className="text-[#2878C8]" />
          <span className="font-semibold">42K+</span>
        </div>
        <div className="flex items-center gap-1.5 text-xs text-[#172B3A] dark:text-slate-300">
          <Calendar size={14} className="text-[#35A58A]" />
          <span className="font-semibold">2013</span>
        </div>
      </div>
    </div>
  );
}

export default RepositoryOverview;
