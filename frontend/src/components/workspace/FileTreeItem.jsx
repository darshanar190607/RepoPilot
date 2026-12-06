import { useState } from "react";
import {
  ChevronRight,
  ChevronDown,
  Folder,
  FolderOpen,
  FileCode2,
  FileJson,
  FileText
} from "lucide-react";

function getFileIcon(name) {
  const lower = (name || "").toLowerCase();
  if (lower.endsWith(".json")) {
    return <FileJson size={14} className="shrink-0 text-amber-500" />;
  }
  if (lower.endsWith(".md") || lower.endsWith(".txt")) {
    return <FileText size={14} className="shrink-0 text-slate-400" />;
  }
  return <FileCode2 size={14} className="shrink-0 text-[#2878C8]" />;
}

export default function FileTreeItem({
  node,
  depth = 0,
  selectedPath,
  onSelectFile
}) {
  const [expanded, setExpanded] = useState(depth < 1);
  const isFolder = node.type === "tree";
  const isSelected = !isFolder && node.path === selectedPath;

  const handleClick = () => {
    if (isFolder) {
      setExpanded((prev) => !prev);
    } else {
      onSelectFile(node.path);
    }
  };

  return (
    <div>
      <button
        type="button"
        onClick={handleClick}
        style={{ paddingLeft: `${depth * 14 + 8}px` }}
        className={`flex w-full items-center gap-1.5 rounded-lg py-1.5 pr-2 text-left text-xs transition ${
          isSelected
            ? "bg-[#2878C8] font-semibold text-white"
            : "text-[#172B3A] hover:bg-slate-100 dark:text-slate-300 dark:hover:bg-slate-800"
        }`}
      >
        {isFolder ? (
          <>
            {expanded ? (
              <ChevronDown size={13} className="shrink-0 opacity-70" />
            ) : (
              <ChevronRight size={13} className="shrink-0 opacity-70" />
            )}
            {expanded ? (
              <FolderOpen size={14} className="shrink-0 text-amber-500" />
            ) : (
              <Folder size={14} className="shrink-0 text-amber-500" />
            )}
          </>
        ) : (
          <>
            <span className="w-3 shrink-0" />
            {getFileIcon(node.name)}
          </>
        )}
        <span className="truncate">{node.name}</span>
      </button>

      {isFolder && expanded && node.children?.length > 0 && (
        <div>
          {node.children.map((child) => (
            <FileTreeItem
              key={child.path}
              node={child}
              depth={depth + 1}
              selectedPath={selectedPath}
              onSelectFile={onSelectFile}
            />
          ))}
        </div>
      )}
    </div>
  );
}
