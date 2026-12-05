import { PowerOff, ShieldCheck } from "lucide-react";

const DEVICE_WIDTHS = {
  desktop: "w-full",
  tablet: "w-[768px] max-w-full",
  mobile: "w-[375px] max-w-full"
};

const DEMO_HTML = `<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <style>
    * { box-sizing: border-box; margin: 0; padding: 0; font-family: Inter, Arial, sans-serif; }
    body { background: linear-gradient(135deg, #f4f7fa 0%, #dbeafe 100%); color: #172b3a; min-height: 100vh; display: flex; flex-direction: column; }
    header { background: #111c30; color: white; display: flex; justify-content: space-between; align-items: center; padding: 16px 28px; }
    .brand { font-weight: 700; font-size: 17px; display: flex; align-items: center; gap: 8px; }
    .dot { width: 10px; height: 10px; border-radius: 999px; background: #3b82f6; display: inline-block; }
    nav { display: flex; gap: 20px; font-size: 13px; color: #cbd5e1; }
    main { flex: 1; display: flex; align-items: center; justify-content: space-between; gap: 32px; padding: 48px 36px; max-width: 900px; margin: 0 auto; width: 100%; flex-wrap: wrap; }
    .hero-text { max-width: 420px; }
    h1 { font-size: clamp(26px, 4vw, 38px); line-height: 1.15; margin-bottom: 12px; color: #172b3a; }
    p { color: #475569; line-height: 1.6; margin-bottom: 22px; font-size: 15px; }
    .btn { background: #2878C8; color: white; border: none; padding: 11px 22px; border-radius: 10px; font-weight: 600; cursor: pointer; font-size: 14px; }
    .btn:hover { background: #1f65ac; }
    .preview-card { background: white; border: 1px solid #e2e8f0; border-radius: 16px; padding: 20px; width: 260px; box-shadow: 0 12px 30px rgba(23, 59, 87, 0.08); }
    .preview-card h3 { font-size: 14px; color: #173b57; margin-bottom: 10px; }
    .line { height: 8px; border-radius: 999px; background: #e2e8f0; margin-bottom: 8px; }
    .line.blue { background: #2878C8; width: 70%; }
    .line.teal { background: #35A58A; width: 52%; }
  </style>
</head>
<body>
  <header>
    <div class="brand"><span class="dot"></span> MyApp</div>
    <nav><span>Home</span><span>About</span><span>Contact</span></nav>
  </header>
  <main>
    <div class="hero-text">
      <h1>Hello from RepoMind!</h1>
      <p>Experience the real application running inside an isolated preview environment.</p>
      <button class="btn" onclick="this.textContent='Container Healthy ✓'">Get Started</button>
    </div>
    <div class="preview-card">
      <h3>Runtime Status</h3>
      <div class="line blue"></div>
      <div class="line teal"></div>
      <div class="line"></div>
    </div>
  </main>
</body>
</html>`;

function PreviewFrame({
  previewUrl,
  device,
  isRunning,
  isBooting = false,
  refreshKey,
  isDemo = true
}) {
  const widthClass = DEVICE_WIDTHS[device] || DEVICE_WIDTHS.desktop;

  return (
    <div className="flex flex-col items-center justify-center bg-[#F4F7FA] p-4 sm:p-6 dark:bg-[#0B1220]">
      {!isRunning ? (
        <div className="flex h-[480px] w-full flex-col items-center justify-center rounded-2xl border border-dashed border-slate-300 bg-white p-8 text-center dark:border-slate-700 dark:bg-[#172338]">
          <div className="mb-4 flex h-14 w-14 items-center justify-center rounded-2xl bg-slate-100 text-[#64748B] dark:bg-[#111C30] dark:text-slate-400">
            <PowerOff size={26} />
          </div>
          <h3 className="text-lg font-semibold text-[#172B3A] dark:text-white">
            Live Preview Stopped
          </h3>
          <p className="mt-1.5 max-w-md text-sm text-[#64748B] dark:text-slate-400">
            Click Start in the toolbar above to launch the preview environment.
          </p>
        </div>
      ) : isBooting ? (
        <div className="flex h-[480px] w-full flex-col items-center justify-center rounded-2xl border border-slate-200 bg-white p-8 text-center dark:border-slate-700 dark:bg-[#172338]">
          <div className="h-10 w-10 animate-spin rounded-full border-4 border-slate-200 border-t-[#2878C8] dark:border-slate-700 dark:border-t-[#2878C8]" />
          <h3 className="mt-4 text-base font-semibold text-[#172B3A] dark:text-white">
            Installing dependencies & booting container...
          </h3>
          <p className="mt-1.5 max-w-md text-xs text-[#64748B] dark:text-slate-400">
            This can take 15–120 seconds on the first run depending on package count. The preview will appear automatically once ready.
          </p>
        </div>
      ) : (
        <div
          className={`${widthClass} overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-lg transition-all duration-300 dark:border-slate-700 dark:bg-[#172338]`}
        >
          <div className="flex items-center justify-between border-b border-slate-200 bg-slate-50 px-4 py-2 text-xs text-[#64748B] dark:border-slate-800 dark:bg-[#111C30] dark:text-slate-400">
            <div className="flex items-center gap-1.5">
              <span className="h-2.5 w-2.5 rounded-full bg-rose-400" />
              <span className="h-2.5 w-2.5 rounded-full bg-amber-400" />
              <span className="h-2.5 w-2.5 rounded-full bg-emerald-400" />
            </div>
            <div className="flex items-center gap-1.5 font-medium text-[#35A58A]">
              <ShieldCheck size={14} />
              <span>Isolated Sandbox</span>
            </div>
          </div>

          <iframe
            key={refreshKey}
            title="RepoMind Live Preview"
            src={isDemo ? undefined : previewUrl}
            srcDoc={isDemo ? DEMO_HTML : undefined}
            sandbox="allow-scripts allow-forms allow-same-origin"
            className="h-[500px] w-full border-0 bg-white"
          />
        </div>
      )}
    </div>
  );
}

export default PreviewFrame;
