function StatCard({ title, value, description, icon: Icon, trend }) {
  return (
    <div className="rounded-2xl border border-slate-200 bg-white p-5 transition hover:shadow-sm dark:border-slate-800 dark:bg-[#172338]">
      <div className="mb-4 flex items-center justify-between">
        <p className="text-sm font-medium text-[#64748B] dark:text-slate-400">
          {title}
        </p>

        {Icon && (
          <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-blue-50 text-[#2878C8] dark:bg-blue-950/60 dark:text-blue-400">
            <Icon size={20} />
          </div>
        )}
      </div>

      <div className="flex items-baseline justify-between gap-2">
        <h2 className="text-3xl font-bold text-[#172B3A] dark:text-white">
          {value}
        </h2>

        {trend && (
          <span className="rounded-full bg-emerald-50 px-2.5 py-0.5 text-xs font-semibold text-[#35A58A] dark:bg-emerald-950/50 dark:text-emerald-300">
            {trend}
          </span>
        )}
      </div>

      <p className="mt-2 text-xs text-[#64748B] dark:text-slate-400">
        {description}
      </p>
    </div>
  );
}

export default StatCard;
