import { FolderOpen } from "lucide-react";

function EmptyState({ title, description, action }) {
  return (
    <div className="flex flex-col items-center justify-center rounded-2xl border border-dashed border-slate-300 bg-white p-10 text-center dark:border-slate-700 dark:bg-[#172338]">
      <div className="mb-3 flex h-12 w-12 items-center justify-center rounded-2xl bg-slate-100 text-[#64748B] dark:bg-[#111C30] dark:text-slate-400">
        <FolderOpen size={24} />
      </div>
      <h3 className="text-base font-semibold text-[#172B3A] dark:text-white">
        {title}
      </h3>
      <p className="mt-1 max-w-sm text-xs text-[#64748B] dark:text-slate-400">
        {description}
      </p>
      {action && <div className="mt-4">{action}</div>}
    </div>
  );
}

export default EmptyState;
