import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import RepositoryHeader from "../components/workspace/RepositoryHeader";
import FileExplorer from "../components/workspace/FileExplorer";
import CodeViewer from "../components/workspace/CodeViewer";
import PreviewPanel from "../components/workspace/PreviewPanel";
import {
  getRepositoryTree,
  getRepositoryFile,
  getRepositoryFramework
} from "../services/repositoryService";

export default function RepositoryWorkspace() {
  const { owner, repo } = useParams();
  const [branch, setBranch] = useState("main");
  const [files, setFiles] = useState([]);
  const [treeLoading, setTreeLoading] = useState(true);
  const [selectedPath, setSelectedPath] = useState("");
  const [fileData, setFileData] = useState(null);
  const [fileLoading, setFileLoading] = useState(false);
  const [fileError, setFileError] = useState("");
  const [frameworkInfo, setFrameworkInfo] = useState(null);

  useEffect(() => {
    if (!owner || !repo) return;
    let active = true;

    const loadWorkspace = async () => {
      setTreeLoading(true);
      setFileData(null);
      setSelectedPath("");
      try {
        const [treeRes, fwRes] = await Promise.all([
          getRepositoryTree(owner, repo, branch),
          getRepositoryFramework(owner, repo, branch).catch(() => null)
        ]);
        if (!active) return;

        const treeFiles = Array.isArray(treeRes?.files) ? treeRes.files : [];
        setFiles(treeFiles);
        setFrameworkInfo(fwRes);

        const defaultFile =
          treeFiles.find((f) => f.path === "README.md") ||
          treeFiles.find((f) => f.path === "package.json") ||
          treeFiles.find((f) => f.type === "blob");
        if (defaultFile) {
          handleSelectFile(defaultFile.path);
        }
      } catch {
        if (active) setFiles([]);
      } finally {
        if (active) setTreeLoading(false);
      }
    };

    loadWorkspace();
    return () => {
      active = false;
    };
  }, [owner, repo, branch]);

  const handleSelectFile = async (path) => {
    setSelectedPath(path);
    setFileLoading(true);
    setFileError("");
    try {
      const data = await getRepositoryFile(owner, repo, path, branch);
      setFileData(data);
    } catch (err) {
      setFileData(null);
      setFileError(
        err?.response?.data?.message ||
          err?.message ||
          "Could not load file content."
      );
    } finally {
      setFileLoading(false);
    }
  };

  return (
    <div className="space-y-4">
      <RepositoryHeader
        owner={owner}
        repo={repo}
        branch={branch}
        onBranchChange={setBranch}
        frameworkInfo={frameworkInfo}
      />

      <div className="grid gap-4 lg:grid-cols-12">
        <div className="lg:col-span-3">
          <FileExplorer
            files={files}
            selectedPath={selectedPath}
            onSelectFile={handleSelectFile}
            loading={treeLoading}
          />
        </div>

        <div className="lg:col-span-5">
          <CodeViewer
            fileData={fileData}
            loading={fileLoading}
            error={fileError}
          />
        </div>

        <div className="lg:col-span-4">
          <PreviewPanel owner={owner} repo={repo} />
        </div>
      </div>
    </div>
  );
}
