import { Cpu } from "lucide-react";

function TechnologyStack({ techStack }) {
  if (!techStack) return null;

  const categories = Array.isArray(techStack)
    ? [{ label: "Technologies", items: techStack }]
    : [
        { label: "Frontend", items: techStack.frontend },
        { label: "Backend", items: techStack.backend },
        { label: "Database", items: techStack.database },
        { label: "Cloud", items: techStack.cloud },
        { label: "DevOps", items: techStack.devops },
        { label: "Tools", items: techStack.tools }
      ].filter((group) => Array.isArray(group.items) && group.items.length > 0);

  if (!categories.length) return null;

  return (
    <div className="rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-[#172338]">
      <div className="mb-4 flex items-center gap-2">
        <Cpu size={18} className="text-[#2878C8]" />
        <h3 className="text-sm font-semibold text-[#172B3A] dark:text-white">
          Detected Technology Stack
        </h3>
      </div>

      <div className="space-y-3">
        {categories.map((group) => (
          <div key={group.label}>
            <p className="mb-1.5 text-xs font-semibold text-[#64748B] dark:text-slate-400">
              {group.label}
            </p>
            <div className="flex flex-wrap gap-2">
              {group.items.map((tech) => (
                <span
                  key={`${group.label}-${tech}`}
                  className="rounded-lg bg-blue-50 px-3 py-1 text-xs font-semibold text-[#2878C8] dark:bg-blue-950/60 dark:text-blue-300"
                >
                  {tech}
                </span>
              ))}
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}

export default TechnologyStack;
