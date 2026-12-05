import { ArrowRight, Code2, GitBranch, ShieldCheck } from "lucide-react";

const POPULAR_REPOS = [
  "facebook/react",
  "microsoft/vscode",
  "spring-projects/spring-boot"
];

function RepositoryInput({
  repoUrl,
  branch,
  onChange,
  onBranchChange,
  onValidate,
  onSubmit,
  isLoading
}) {
  const handleQuickSelect = (slug) => {
    onChange(`https://github.com/${slug}`);
  };

  return (
    <div className="mx-auto max-w-4xl rounded-2xl border border-slate-200 bg-white p-6 sm:p-10 text-center shadow-xs dark:border-slate-800 dark:bg-[#172338]">
      <div className="mx-auto mb-4 flex h-12 w-12 items-center justify-center rounded-2xl bg-blue-50 text-[#2878C8] dark:bg-blue-950/60 dark:text-blue-400">
        <Code2 size={24} />
      </div>

      <h1 className="text-2xl font-bold text-[#172B3A] sm:text-3xl dark:text-white">
        Analyze a Repository
      </h1>
      <p className="mt-1.5 text-sm text-[#64748B] dark:text-slate-400">
        Paste a GitHub URL to validate metadata or run full AI analysis
      </p>

      <form
        onSubmit={onSubmit}
        className="mt-6 flex flex-col gap-3 sm:flex-row sm:items-center"
      >
        <input
          type="url"
          required
          value={repoUrl}
          onChange={(e) => onChange(e.target.value)}
          placeholder="https://github.com/user/repo"
          className="flex-1 rounded-xl border border-slate-200 bg-[#F4F7FA]/60 px-4 py-3 text-sm text-[#172B3A] placeholder:text-[#64748B] outline-none transition focus:border-[#2878C8] focus:bg-white dark:border-slate-700 dark:bg-[#111C30] dark:text-white dark:placeholder:text-slate-400"
        />

        <div className="flex items-center gap-2 rounded-xl border border-slate-200 bg-[#F4F7FA]/60 px-3 py-3 sm:w-36 dark:border-slate-700 dark:bg-[#111C30]">
          <GitBranch size={15} className="shrink-0 text-[#64748B]" />
          <input
            type="text"
            value={branch}
            onChange={(e) => onBranchChange(e.target.value)}
            placeholder="branch (auto)"
            aria-label="Branch name"
            className="w-full bg-transparent text-xs text-[#172B3A] placeholder:text-[#64748B] outline-none dark:text-white"
          />
        </div>

        <button
          type="button"
          onClick={onValidate}
          disabled={isLoading}
          className="inline-flex items-center justify-center gap-1.5 rounded-xl border border-slate-200 bg-white px-4 py-3 text-sm font-semibold text-[#172B3A] transition hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-60 dark:border-slate-700 dark:bg-[#111C30] dark:text-slate-200 dark:hover:bg-slate-800"
        >
          <ShieldCheck size={16} className="text-[#35A58A]" />
          Validate
        </button>

        <button
          type="submit"
          disabled={isLoading}
          className="inline-flex items-center justify-center gap-2 rounded-xl bg-[#2878C8] px-5 py-3 text-sm font-semibold text-white shadow-sm transition hover:bg-[#1f65ac] disabled:cursor-not-allowed disabled:opacity-60"
        >
          {isLoading ? "Analyzing..." : "Analyze Repository"}
          <ArrowRight size={16} />
        </button>
      </form>

      <div className="mt-6">
        <p className="text-xs font-medium text-[#64748B] dark:text-slate-400">
          Try these popular repositories:
        </p>
        <div className="mt-2.5 flex flex-wrap items-center justify-center gap-2">
          {POPULAR_REPOS.map((slug) => (
            <button
              key={slug}
              type="button"
              onClick={() => handleQuickSelect(slug)}
              className="rounded-lg border border-slate-200 bg-[#F4F7FA] px-3 py-1.5 text-xs font-medium text-[#173B57] transition hover:border-[#2878C8]/50 hover:bg-blue-50 dark:border-slate-700 dark:bg-[#111C30] dark:text-slate-300 dark:hover:border-blue-500/50"
            >
              {slug}
            </button>
          ))}
        </div>
      </div>
    </div>
  );
}

export default RepositoryInput;
