import { useEffect, useId, useState } from "react";
import mermaid from "mermaid";
import { useTheme } from "../../context/ThemeContext";

const DEFAULT_DIAGRAM = `flowchart TB
  subgraph Client["Client"]
    direction LR
    Web["Web Browser"]
    Mobile["Mobile App"]
  end

  subgraph Backend["Backend API"]
    direction TB
    Rest["REST API Service"]
    Auth["Auth Service"]
    Logic["Business Logic Service"]
    Rest --> Auth
    Rest --> Logic
  end

  subgraph DataLayer["Data Layer"]
    direction TB
    Cache[("Redis Cache")]
    Queue[("Message Queue")]
    DB[("Primary Database")]
  end

  Worker["Background Worker"]

  Web --> Rest
  Mobile --> Rest
  Logic --> Cache
  Logic --> DB
  Logic --> Queue
  Queue --> Worker
  Worker --> DB`;

export default function MermaidDiagram({ chart }) {
  const { theme } = useTheme();
  const uniqueId = useId().replace(/:/g, "");
  const [svg, setSvg] = useState("");
  const [renderError, setRenderError] = useState(false);

  const diagramSource = (chart && chart.trim()) || DEFAULT_DIAGRAM;

  useEffect(() => {
    let active = true;

    const renderDiagram = async () => {
      setRenderError(false);

      mermaid.initialize({
        startOnLoad: false,
        securityLevel: "loose",
        flowchart: {
          curve: "basis",
          padding: 18,
          nodeSpacing: 42,
          rankSpacing: 52,
          htmlLabels: true
        },
        theme: theme === "dark" ? "dark" : "base",
        themeVariables:
          theme === "dark"
            ? {
                primaryColor: "#172338",
                primaryTextColor: "#F8FAFC",
                primaryBorderColor: "#3B82F6",
                lineColor: "#94A3B8",
                secondaryColor: "#1E293B",
                tertiaryColor: "#0F172A",
                clusterBkg: "#0F172A",
                clusterBorder: "#475569",
                fontFamily: "Inter, Arial, sans-serif"
              }
            : {
                primaryColor: "#D1EFEA",
                primaryTextColor: "#172B3A",
                primaryBorderColor: "#94A3B8",
                lineColor: "#0F172A",
                secondaryColor: "#F1F0DA",
                tertiaryColor: "#F8FAFC",
                clusterBkg: "#F8FAFC",
                clusterBorder: "#1E293B",
                fontFamily: "Inter, Arial, sans-serif"
              }
      });

      try {
        const { svg: renderedSvg } = await mermaid.render(
          `repomind-mermaid-${uniqueId}-${Date.now()}`,
          diagramSource
        );
        if (active) {
          setSvg(renderedSvg);
        }
      } catch {
        if (active) {
          setRenderError(true);
          setSvg("");
        }
      }
    };

    renderDiagram();

    return () => {
      active = false;
    };
  }, [diagramSource, theme, uniqueId]);

  if (renderError) {
    return (
      <div className="rounded-xl border border-amber-200 bg-amber-50 p-4 dark:border-amber-900/50 dark:bg-amber-950/30">
        <p className="mb-2 text-xs font-semibold text-amber-800 dark:text-amber-300">
          Mermaid Source (could not auto-render SVG)
        </p>
        <pre className="overflow-x-auto text-[11px] text-[#173B57] dark:text-blue-300">
          {diagramSource}
        </pre>
      </div>
    );
  }

  return (
    <div
      className="w-full overflow-x-auto rounded-2xl border border-slate-200 bg-white p-6 dark:border-slate-700 dark:bg-[#0B1220]"
      style={{
        backgroundImage:
          theme === "dark"
            ? "radial-gradient(#334155 1px, transparent 1px)"
            : "radial-gradient(#CBD5E1 1.1px, transparent 1.1px)",
        backgroundSize: "22px 22px"
      }}
    >
      <div
        className="flex min-w-[480px] justify-center [&_svg]:h-auto [&_svg]:max-w-full"
        dangerouslySetInnerHTML={{ __html: svg }}
      />
    </div>
  );
}
