import { useEffect, useState } from "react";
import { MonitorPlay } from "lucide-react";
import PreviewToolbar from "./PreviewToolbar";
import ExecutionLogs from "./ExecutionLogs";
import {
  startPreview,
  stopPreview,
  getPreviewStatus,
  getPreviewLogs
} from "../../services/previewService";

export default function PreviewPanel({ owner, repo }) {
  const repoUrl = `https://github.com/${owner}/${repo}`;
  const [status, setStatus] = useState("IDLE");
  const [previewId, setPreviewId] = useState(null);
  const [previewUrl, setPreviewUrl] = useState("");
  const [refreshKey, setRefreshKey] = useState(0);
  const [isLaunching, setIsLaunching] = useState(false);
  const [logs, setLogs] = useState([]);

  const addLog = (message) => {
    const time = new Date().toLocaleTimeString();
    setLogs((prev) => [...prev.slice(-25), { time, message }]);
  };

  useEffect(() => {
    if (status !== "BOOTING" || !previewUrl) return;
    let cancelled = false;
    const probe = async () => {
      try {
        await fetch(previewUrl, { mode: "no-cors" });
        if (!cancelled) {
          setStatus("RUNNING");
          setRefreshKey((k) => k + 1);
          addLog(`Application ready at ${previewUrl}`);
        }
      } catch {
        // Still booting
      }
    };
    const timer = setInterval(probe, 3000);
    return () => {
      cancelled = true;
      clearInterval(timer);
    };
  }, [status, previewUrl]);

  useEffect(() => {
    if (!previewId || (status !== "RUNNING" && status !== "BOOTING")) return;
    const timer = setInterval(async () => {
      try {
        const [res, logData] = await Promise.all([
          getPreviewStatus(previewId),
          getPreviewLogs(previewId).catch(() => null)
        ]);

        if (Array.isArray(logData?.logs) && logData.logs.length > 0) {
          const time = new Date().toLocaleTimeString();
          setLogs(
            logData.logs.slice(-25).map((line) => ({ time, message: line }))
          );
        }

        if (res?.status === "STOPPED") {
          setStatus("STOPPED");
          addLog(res.message || "Container stopped.");
        }
      } catch {
        // Ignore transient poll errors
      }
    }, 5000);
    return () => clearInterval(timer);
  }, [previewId, status]);

  const handleRun = async () => {
    setIsLaunching(true);
    setLogs([]);
    addLog(`Starting Docker preview for ${owner}/${repo}...`);
    try {
      const data = await startPreview(repoUrl);
      if (data.status === "RUNNING" && data.previewUrl) {
        setPreviewId(data.previewId);
        setPreviewUrl(data.previewUrl);
        setStatus("BOOTING");
        addLog(
          `${data.framework || "App"} container started (${data.previewUrl}). Installing dependencies...`
        );
      } else {
        setStatus("STOPPED");
        addLog(data.message || `Preview status: ${data.status}`);
      }
    } catch (err) {
      setStatus("STOPPED");
      addLog(
        err?.response?.data?.message ||
          err?.message ||
          "Failed to start preview."
      );
    } finally {
      setIsLaunching(false);
    }
  };

  const handleStop = async () => {
    if (previewId) {
      try {
        await stopPreview(previewId);
      } catch {
        // Ignore stop errors
      }
    }
    setPreviewId(null);
    setPreviewUrl("");
    setStatus("IDLE");
    addLog("Preview stopped and container cleaned up.");
  };

  return (
    <div className="flex h-[620px] flex-col overflow-hidden rounded-2xl border border-slate-200 bg-white dark:border-slate-800 dark:bg-[#172338]">
      <PreviewToolbar
        status={status}
        isLaunching={isLaunching}
        onRun={handleRun}
        onStop={handleStop}
        onRefresh={() => setRefreshKey((k) => k + 1)}
        onOpenNewTab={() =>
          previewUrl && window.open(previewUrl, "_blank", "noopener,noreferrer")
        }
        previewUrl={previewUrl}
      />

      <div className="flex-1 bg-[#F4F7FA] dark:bg-[#0B1220]">
        {status === "RUNNING" && previewUrl ? (
          <iframe
            key={refreshKey}
            title="Workspace Live Preview"
            src={previewUrl}
            sandbox="allow-scripts allow-forms allow-same-origin"
            className="h-full w-full border-0 bg-white"
          />
        ) : status === "BOOTING" ? (
          <div className="flex h-full flex-col items-center justify-center p-6 text-center">
            <div className="h-8 w-8 animate-spin rounded-full border-4 border-slate-200 border-t-[#2878C8] dark:border-slate-700" />
            <p className="mt-3 text-xs font-semibold text-[#172B3A] dark:text-white">
              Installing dependencies & booting...
            </p>
          </div>
        ) : (
          <div className="flex h-full flex-col items-center justify-center p-6 text-center">
            <div className="mb-3 flex h-12 w-12 items-center justify-center rounded-2xl bg-blue-50 text-[#2878C8] dark:bg-blue-950/60">
              <MonitorPlay size={22} />
            </div>
            <p className="text-xs font-semibold text-[#172B3A] dark:text-white">
              Live Preview Ready
            </p>
            <p className="mt-1 text-[11px] text-[#64748B] dark:text-slate-400">
              Click Run Project above to launch this repository in Docker.
            </p>
          </div>
        )}
      </div>

      <ExecutionLogs logs={logs} />
    </div>
  );
}
