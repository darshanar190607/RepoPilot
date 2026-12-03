import {
  ArrowRight,
  PlayCircle,
  Sparkles,
  CheckCircle2,
  GitBranch,
  Code2
} from "lucide-react";
import { useNavigate } from "react-router-dom";

function WelcomeBanner() {
  const navigate = useNavigate();

  const highlights = [
    "Code Overview",
    "Tech Stack",
    "Architecture",
    "Insights"
  ];

  return (
    <section className="animate-fade-in-up relative overflow-hidden rounded-2xl border border-slate-200 bg-gradient-to-br from-white via-[#F4F7FA] to-blue-100/70 p-6 sm:p-8 dark:border-slate-800 dark:from-[#172338] dark:via-[#111C30] dark:to-[#0F1E36]">
      {/* Subtle decorative glow */}
      <div className="pointer-events-none absolute -top-20 right-16 h-64 w-64 rounded-full bg-[#2878C8]/15 blur-3xl dark:bg-[#2878C8]/25" />
      <div className="pointer-events-none absolute -bottom-16 right-48 h-52 w-52 rounded-full bg-[#35A58A]/10 blur-3xl dark:bg-[#35A58A]/20" />

      <div className="relative flex flex-col justify-between gap-8 lg:flex-row lg:items-center">
        <div className="max-w-xl">
          <span className="inline-flex items-center gap-1.5 rounded-full bg-blue-50 px-3 py-1 text-xs font-semibold text-[#2878C8] dark:bg-blue-950/70 dark:text-blue-300">
            <Sparkles size={14} />
            AI-POWERED ENGINEERING INTELLIGENCE
          </span>

          <h1 className="mt-4 text-3xl font-bold tracking-tight text-[#172B3A] sm:text-4xl dark:text-white">
            Welcome to{" "}
            <span className="text-[#2878C8]">RepoMind</span>
          </h1>

          <p className="mt-2 text-base font-medium text-[#173B57] dark:text-blue-200">
            Understand. Analyze. Explore.
          </p>

          <p className="mt-2 text-sm leading-relaxed text-[#64748B] dark:text-slate-400">
            Get deep insights about any GitHub repository with AI-powered analysis,
            architecture diagrams, and live previews.
          </p>

          <div className="mt-6 flex flex-wrap items-center gap-3">
            <button
              onClick={() => navigate("/analyze")}
              className="inline-flex items-center gap-2 rounded-xl bg-[#2878C8] px-5 py-2.5 text-sm font-semibold text-white shadow-sm transition hover:-translate-y-0.5 hover:bg-[#1f65ac]"
            >
              Analyze Repository
              <ArrowRight size={16} />
            </button>

            <button
              onClick={() => navigate("/live-preview")}
              className="inline-flex items-center gap-2 rounded-xl border border-slate-200 bg-white px-5 py-2.5 text-sm font-semibold text-[#172B3A] transition hover:-translate-y-0.5 hover:bg-slate-50 dark:border-slate-700 dark:bg-[#172338] dark:text-slate-200 dark:hover:bg-slate-800"
            >
              <PlayCircle size={16} className="text-[#2878C8]" />
              Live Preview
            </button>
          </div>
        </div>

        {/* Laptop illustration + floating animated cards */}
        <div className="relative mx-auto flex w-full max-w-md items-center justify-center py-4 lg:mx-0">
          {/* Floating left code badge */}
          <div className="animate-float-medium absolute top-10 left-0 z-20 hidden items-center gap-2 rounded-xl border border-slate-200/80 bg-white/95 px-3 py-2 shadow-md backdrop-blur-xs sm:flex dark:border-slate-700 dark:bg-[#172338]/95">
            <div className="flex h-7 w-7 items-center justify-center rounded-lg bg-blue-50 text-[#2878C8] dark:bg-blue-950/70">
              <Code2 size={15} />
            </div>
            <span className="text-xs font-semibold text-[#172B3A] dark:text-slate-200">
              AST Parsed
            </span>
          </div>

          {/* Laptop mockup */}
          <div className="animate-float-slow relative z-10 w-64 sm:w-72">
            {/* Screen */}
            <div className="rounded-t-2xl border-4 border-[#173B57] bg-gradient-to-br from-[#0B1220] via-[#132238] to-[#173B57] p-4 shadow-2xl dark:border-slate-700">
              <div className="mb-3 flex items-center justify-between">
                <div className="flex gap-1.5">
                  <span className="h-2 w-2 rounded-full bg-rose-400" />
                  <span className="h-2 w-2 rounded-full bg-amber-400" />
                  <span className="h-2 w-2 rounded-full bg-emerald-400" />
                </div>
                <span className="text-[10px] font-medium text-blue-300/80">
                  repomind.ai
                </span>
              </div>

              <div className="flex flex-col items-center justify-center py-5">
                <div className="flex h-14 w-14 items-center justify-center rounded-2xl bg-[#2878C8]/20 text-blue-400 ring-1 ring-blue-400/40">
                  <GitBranch size={28} />
                </div>
                <div className="mt-3 h-2 w-28 rounded-full bg-slate-700">
                  <div className="h-2 w-20 animate-pulse rounded-full bg-[#2878C8]" />
                </div>
                <span className="mt-2 text-[11px] font-medium text-slate-300">
                  Scanning Repository...
                </span>
              </div>
            </div>

            {/* Laptop base */}
            <div className="mx-auto h-3 w-[108%] -translate-x-[3.7%] rounded-b-xl bg-gradient-to-r from-slate-300 via-slate-100 to-slate-300 shadow-md dark:from-slate-700 dark:via-slate-600 dark:to-slate-700">
              <div className="mx-auto h-1 w-14 rounded-b-md bg-slate-400 dark:bg-slate-500" />
            </div>
          </div>

          {/* Floating AI Analysis badge */}
          <div className="animate-float-medium absolute -top-1 right-2 z-20 flex items-center gap-2 rounded-xl border border-blue-200/80 bg-white/95 px-3 py-2 shadow-lg backdrop-blur-xs dark:border-blue-800/60 dark:bg-[#172338]/95">
            <Sparkles size={15} className="text-[#2878C8]" />
            <span className="text-xs font-semibold text-[#172B3A] dark:text-white">
              AI Analysis in Seconds
            </span>
          </div>

          {/* Floating checklist card */}
          <div className="animate-float-slow absolute -right-1 bottom-0 z-20 hidden w-44 space-y-2 rounded-2xl border border-slate-200/90 bg-white/95 p-3 shadow-xl backdrop-blur-xs sm:block dark:border-slate-700 dark:bg-[#172338]/95">
            {highlights.map((item) => (
              <div key={item} className="flex items-center gap-2">
                <CheckCircle2 size={14} className="shrink-0 text-[#35A58A]" />
                <span className="text-xs font-semibold text-[#172B3A] dark:text-slate-200">
                  {item}
                </span>
              </div>
            ))}
          </div>
        </div>
      </div>
    </section>
  );
}

export default WelcomeBanner;
