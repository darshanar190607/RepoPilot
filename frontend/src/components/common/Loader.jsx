function Loader({ message = "Analyzing repository with AI..." }) {
  return (
    <div className="flex flex-col items-center justify-center rounded-2xl border border-slate-200 bg-white p-10 text-center dark:border-slate-800 dark:bg-[#172338]">
      <div className="h-10 w-10 animate-spin rounded-full border-4 border-slate-200 border-t-[#2878C8] dark:border-slate-700 dark:border-t-[#2878C8]" />
      <p className="mt-4 text-sm font-semibold text-[#172B3A] dark:text-white">
        {message}
      </p>
      <p className="mt-1 text-xs text-[#64748B] dark:text-slate-400">
        Fetching repository tree, dependencies, and AI insights...
      </p>
    </div>
  );
}

export default Loader;
