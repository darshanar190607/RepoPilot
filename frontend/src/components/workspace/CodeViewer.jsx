import Editor from "@monaco-editor/react";
import { FileCode2 } from "lucide-react";
import { useTheme } from "../../context/ThemeContext";

function detectLanguage(path = "") {
  const lower = path.toLowerCase();
  if (lower.endsWith(".jsx") || lower.endsWith(".js") || lower.endsWith(".mjs")) {
    return "javascript";
  }
  if (lower.endsWith(".tsx") || lower.endsWith(".ts")) return "typescript";
  if (lower.endsWith(".java")) return "java";
  if (lower.endsWith(".py")) return "python";
  if (lower.endsWith(".json")) return "json";
  if (lower.endsWith(".html")) return "html";
  if (lower.endsWith(".css")) return "css";
  if (lower.endsWith(".xml") || lower.endsWith(".pom")) return "xml";
  if (lower.endsWith(".yml") || lower.endsWith(".yaml")) return "yaml";
  if (lower.endsWith(".md")) return "markdown";
  if (lower.endsWith(".sql")) return "sql";
  return "plaintext";
}

export default function CodeViewer({ fileData, loading, error }) {
  const { theme } = useTheme();
  const language = detectLanguage(fileData?.path);

  return (
    <div className="flex h-[620px] flex-col overflow-hidden rounded-2xl border border-slate-200 bg-white dark:border-slate-800 dark:bg-[#172338]">
      <div className="flex items-center justify-between border-b border-slate-200 px-4 py-2.5 dark:border-slate-800">
        <div className="flex min-w-0 items-center gap-2">
          <FileCode2 size={15} className="shrink-0 text-[#2878C8]" />
          <span className="truncate font-mono text-xs font-semibold text-[#172B3A] dark:text-white">
            {fileData?.path || "Select a file"}
          </span>
        </div>

        <div className="flex shrink-0 items-center gap-2 text-[11px] text-[#64748B] dark:text-slate-400">
          {fileData && (
            <>
              <span className="rounded bg-slate-100 px-2 py-0.5 font-mono uppercase dark:bg-[#111C30]">
                {language}
              </span>
              <span>{fileData.size} B</span>
            </>
          )}
        </div>
      </div>

      <div className="flex-1">
        {loading ? (
          <div className="flex h-full items-center justify-center text-xs text-[#64748B]">
            Loading file content...
          </div>
        ) : error ? (
          <div className="flex h-full items-center justify-center p-6 text-center text-xs text-rose-500">
            {error}
          </div>
        ) : !fileData ? (
          <div className="flex h-full items-center justify-center p-6 text-center text-xs text-[#64748B] dark:text-slate-400">
            Select any file from the explorer on the left to inspect its source code.
          </div>
        ) : (
          <Editor
            height="100%"
            language={language}
            value={fileData.content || ""}
            theme={theme === "dark" ? "vs-dark" : "light"}
            options={{
              readOnly: true,
              minimap: { enabled: false },
              fontSize: 13,
              lineNumbers: "on",
              scrollBeyondLastLine: false,
              wordWrap: "on"
            }}
          />
        )}
      </div>
    </div>
  );
}
