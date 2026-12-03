import { ShieldCheck } from "lucide-react";
import LivePreview from "../components/preview/LivePreview";

function LivePreviewPage() {
  return (
    <div className="space-y-6">
      <section className="flex flex-col justify-between gap-4 sm:flex-row sm:items-end">
        <div>
          <h1 className="text-3xl font-bold text-[#172B3A] dark:text-white">
            Live Preview
          </h1>
          <p className="mt-1.5 text-sm text-[#64748B] dark:text-slate-400">
            Test and inspect running repository applications across desktop, tablet, and mobile viewports.
          </p>
        </div>

        <div className="inline-flex items-center gap-2 rounded-xl border border-emerald-200 bg-emerald-50 px-3.5 py-2 text-xs font-medium text-emerald-800 dark:border-emerald-900/50 dark:bg-emerald-950/40 dark:text-emerald-300">
          <ShieldCheck size={15} className="shrink-0" />
          <span>Docker Preview Runner Ready (Demo mode active by default)</span>
        </div>
      </section>

      <LivePreview />
    </div>
  );
}

export default LivePreviewPage;
