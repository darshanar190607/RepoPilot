import { useEffect, useState } from "react";
import { Play, AlertCircle } from "lucide-react";
import PreviewToolbar from "./PreviewToolbar";
import PreviewFrame from "./PreviewFrame";
import {
  startPreview,
  stopPreview,
  getPreviewStatus
} from "../../services/previewService";

function LivePreview() {
  const [repoInput, setRepoInput] = useState("");
  const [device, setDevice] = useState("desktop");
  const [isRunning, setIsRunning] = useState(true);
  const [isBooting, setIsBooting] = useState(false);
  const [isDemo, setIsDemo] = useState(true);
  const [previewId, setPreviewId] = useState(null);
  const [refreshKey, setRefreshKey] = useState(0);
  const [previewUrl, setPreviewUrl] = useState("http://localhost:5173/demo-preview");
  const [statusMessage, setStatusMessage] = useState("");
  const [isLaunching, setIsLaunching] = useState(false);

  // Poll container health while running
  useEffect(() => {
    if (!previewId || isDemo || !isRunning) return;

    const timer = setInterval(async () => {
      try {
        const statusData = await getPreviewStatus(previewId);
        if (statusData?.status === "STOPPED") {
          setIsRunning(false);
          setIsBooting(false);
          setStatusMessage(statusData.message || "Preview container stopped.");
        }
      } catch {
        // Ignore transient polling errors
      }
    }, 10000);

    return () => clearInterval(timer);
  }, [previewId, isDemo, isRunning]);

  // Poll previewUrl until the containerized dev server starts responding
  useEffect(() => {
    if (!isBooting || isDemo || !isRunning || !previewUrl) return;

    let cancelled = false;
    const probe = async () => {
      try {
        await fetch(previewUrl, { mode: "no-cors" });
        if (!cancelled) {
          setIsBooting(false);
          setRefreshKey((prev) => prev + 1);
        }
      } catch {
        // Container still installing dependencies or booting
      }
    };

    probe();
    const timer = setInterval(probe, 3000);
    return () => {
      cancelled = true;
      clearInterval(timer);
    };
  }, [isBooting, isDemo, isRunning, previewUrl]);

  const handleLaunchDocker = async (e) => {
    e.preventDefault();
    const trimmed = repoInput.trim();
    if (!trimmed) return;

    setIsLaunching(true);
    setStatusMessage("");

    try {
      const data = await startPreview(trimmed);
      if (data.status === "RUNNING" && data.previewUrl) {
        setPreviewId(data.previewId);
        setPreviewUrl(data.previewUrl);
        setIsDemo(false);
        setIsRunning(true);
        setIsBooting(true);
        setRefreshKey((prev) => prev + 1);
        setStatusMessage(
          `${data.framework || "App"} running in Docker (${data.previewUrl})`
        );
      } else {
        setStatusMessage(data.message || `Preview status: ${data.status}`);
      }
    } catch (err) {
      setStatusMessage(
        err?.response?.data?.message ||
          err?.message ||
          "Could not start Docker preview."
      );
    } finally {
      setIsLaunching(false);
    }
  };

  const handleRefresh = () => {
    setRefreshKey((prev) => prev + 1);
  };

  const handleToggleRun = async () => {
    if (isRunning && !isDemo && previewId) {
      try {
        await stopPreview(previewId);
        setStatusMessage("Docker container stopped and cleaned up.");
      } catch {
        // Ignore stop errors
      }
      setPreviewId(null);
      setIsBooting(false);
    }
    setIsRunning((prev) => !prev);
  };

  const handleOpenNewTab = () => {
    window.open(previewUrl, "_blank", "noopener,noreferrer");
  };

  return (
    <div className="space-y-4">
      <form
        onSubmit={handleLaunchDocker}
        className="flex flex-col gap-3 rounded-2xl border border-slate-200 bg-white p-4 sm:flex-row sm:items-center dark:border-slate-800 dark:bg-[#172338]"
      >
        <input
          type="url"
          value={repoInput}
          onChange={(e) => setRepoInput(e.target.value)}
          placeholder="https://github.com/user/frontend-repo (launch in isolated Docker)"
          className="flex-1 rounded-xl border border-slate-200 bg-[#F4F7FA]/60 px-4 py-2.5 text-xs text-[#172B3A] outline-none focus:border-[#2878C8] dark:border-slate-700 dark:bg-[#111C30] dark:text-white"
        />
        <button
          type="submit"
          disabled={isLaunching || !repoInput.trim()}
          className="inline-flex items-center justify-center gap-2 rounded-xl bg-[#2878C8] px-4 py-2.5 text-xs font-semibold text-white transition hover:bg-[#1f65ac] disabled:cursor-not-allowed disabled:opacity-60"
        >
          <Play size={14} />
          {isLaunching ? "Starting Container..." : "Launch Docker Preview"}
        </button>
      </form>

      {statusMessage && (
        <div className="flex items-center gap-2 rounded-xl border border-blue-200 bg-blue-50 px-4 py-2.5 text-xs font-medium text-[#173B57] dark:border-blue-900/50 dark:bg-blue-950/40 dark:text-blue-200">
          <AlertCircle size={15} className="shrink-0 text-[#2878C8]" />
          <span>{statusMessage}</span>
        </div>
      )}

      <div className="overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-xs dark:border-slate-800 dark:bg-[#172338]">
        <PreviewToolbar
          previewUrl={previewUrl}
          device={device}
          onDeviceChange={setDevice}
          isRunning={isRunning}
          onRefresh={handleRefresh}
          onToggleRun={handleToggleRun}
          onOpenNewTab={handleOpenNewTab}
        />

        <PreviewFrame
          previewUrl={previewUrl}
          device={device}
          isRunning={isRunning}
          isBooting={isBooting}
          refreshKey={refreshKey}
          isDemo={isDemo}
        />
      </div>
    </div>
  );
}

export default LivePreview;
