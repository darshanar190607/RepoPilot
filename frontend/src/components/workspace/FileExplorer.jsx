import { useMemo, useState } from "react";
import { Search } from "lucide-react";
import FileTreeItem from "./FileTreeItem";

function buildTree(entries = []) {
  const root = [];
  const dirMap = new Map();

  const sorted = [...entries].sort((a, b) => {
    if (a.type !== b.type) return a.type === "tree" ? -1 : 1;
    return a.path.localeCompare(b.path);
  });

  sorted.forEach((item) => {
    const parts = item.path.split("/");
    let currentList = root;
    let currentPath = "";

    parts.forEach((part, index) => {
      currentPath = currentPath ? `${currentPath}/${part}` : part;
      const isLast = index === parts.length - 1;
      const nodeType = isLast ? item.type : "tree";

      if (nodeType === "tree") {
        let dirNode = dirMap.get(currentPath);
        if (!dirNode) {
          dirNode = {
            path: currentPath,
            name: part,
            type: "tree",
            children: []
          };
          dirMap.set(currentPath, dirNode);
          currentList.push(dirNode);
        }
        currentList = dirNode.children;
      } else {
        currentList.push({
          path: item.path,
          name: part,
          type: "blob",
          size: item.size
        });
      }
    });
  });

  return root;
}

export default function FileExplorer({
  files = [],
  selectedPath,
  onSelectFile,
  loading
}) {
  const [filter, setFilter] = useState("");

  const treeNodes = useMemo(() => {
    const filtered = filter.trim()
      ? files.filter((f) =>
          f.path.toLowerCase().includes(filter.trim().toLowerCase())
        )
      : files;
    return buildTree(filtered);
  }, [files, filter]);

  return (
    <div className="flex h-[620px] flex-col rounded-2xl border border-slate-200 bg-white dark:border-slate-800 dark:bg-[#172338]">
      <div className="border-b border-slate-200 p-3 dark:border-slate-800">
        <p className="mb-2 text-xs font-bold uppercase tracking-wider text-[#64748B] dark:text-slate-400">
          File Explorer ({files.length})
        </p>
        <div className="flex items-center gap-2 rounded-lg border border-slate-200 bg-[#F4F7FA] px-2.5 py-1.5 dark:border-slate-700 dark:bg-[#111C30]">
          <Search size={13} className="text-[#64748B]" />
          <input
            value={filter}
            onChange={(e) => setFilter(e.target.value)}
            placeholder="Filter files..."
            className="w-full bg-transparent text-xs text-[#172B3A] outline-none dark:text-white"
          />
        </div>
      </div>

      <div className="flex-1 overflow-y-auto p-2">
        {loading ? (
          <p className="p-3 text-xs text-[#64748B]">Loading repository tree...</p>
        ) : treeNodes.length === 0 ? (
          <p className="p-3 text-xs text-[#64748B]">No files found.</p>
        ) : (
          treeNodes.map((node) => (
            <FileTreeItem
              key={node.path}
              node={node}
              selectedPath={selectedPath}
              onSelectFile={onSelectFile}
            />
          ))
        )}
      </div>
    </div>
  );
}
