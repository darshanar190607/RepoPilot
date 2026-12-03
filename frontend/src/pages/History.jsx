import { useEffect, useMemo, useState } from "react";
import { ArrowRight, Trash2, FolderGit2, Search, AlertCircle } from "lucide-react";
import { useNavigate } from "react-router-dom";
import EmptyState from "../components/common/EmptyState";
import Loader from "../components/common/Loader";
import {
  getAnalysisHistory,
  deleteAnalysisById
} from "../services/repositoryService";

function formatDate(isoString) {
  if (!isoString) return "Recently";
  const date = new Date(isoString);
  return Number.isNaN(date.getTime())
    ? "Recently"
    : date.toLocaleString();
}

function extractTags(result) {
  if (!result?.techStack) return [];
  const { frontend = [], backend = [], database = [] } = result.techStack;
  return [...frontend, ...backend, ...database].slice(0, 4);
}

function History() {
  const navigate = useNavigate();
  const [records, setRecords] = useState([]);
  const [searchTerm, setSearchTerm] = useState("");
  const [statusFilter, setStatusFilter] = useState("ALL");
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    const loadHistory = async () => {
      setIsLoading(true);
      setError("");
      try {
        const data = await getAnalysisHistory();
        if (active) {
          setRecords(Array.isArray(data) ? data : []);
        }
      } catch (err) {
        if (active) {
          setError(
            err?.response?.data?.message ||
              err?.message ||
              "Could not load analysis history from backend."
          );
        }
      } finally {
        if (active) setIsLoading(false);
      }
    };
    loadHistory();
    return () => {
      active = false;
    };
  }, []);

  const filteredRecords = useMemo(() => {
    return records.filter((item) => {
      const name = (item.repoName || item.repoUrl || "").toLowerCase();
      const matchesSearch = name.includes(searchTerm.toLowerCase());
      const itemStatus = (item.status || "COMPLETED").toUpperCase();
      const matchesStatus =
        statusFilter === "ALL" || itemStatus === statusFilter;
      return matchesSearch && matchesStatus;
    });
  }, [records, searchTerm, statusFilter]);

  const handleDelete = async (id) => {
    try {
      await deleteAnalysisById(id);
      setRecords((prev) => prev.filter((item) => item.id !== id));
    } catch (err) {
      setError(
        err?.response?.data?.message ||
          err?.message ||
          "Failed to delete analysis record."
      );
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-3xl font-bold text-[#172B3A] dark:text-white">
            Analysis History
          </h1>
          <p className="mt-1 text-sm text-[#64748B] dark:text-slate-400">
            View your previous repository analyses stored in the database
          </p>
        </div>
      </div>

      {/* Search & Status Filter */}
      <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <div className="flex max-w-md flex-1 items-center gap-2.5 rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 dark:border-slate-700 dark:bg-[#172338]">
          <Search size={16} className="text-[#64748B]" />
          <input
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            placeholder="Filter by repository name or URL..."
            className="w-full bg-transparent text-xs text-[#172B3A] outline-none dark:text-white"
          />
        </div>

        <select
          value={statusFilter}
          onChange={(e) => setStatusFilter(e.target.value)}
          className="rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-xs font-semibold text-[#172B3A] outline-none dark:border-slate-700 dark:bg-[#172338] dark:text-white"
        >
          <option value="ALL">All Statuses</option>
          <option value="COMPLETED">Completed</option>
          <option value="FAILED">Failed</option>
        </select>
      </div>

      {error && (
        <div className="flex items-start gap-3 rounded-2xl border border-rose-200 bg-rose-50 p-4 text-sm text-rose-800 dark:border-rose-900/50 dark:bg-rose-950/40 dark:text-rose-300">
          <AlertCircle size={18} className="mt-0.5 shrink-0" />
          <p className="text-xs">{error}</p>
        </div>
      )}

      {isLoading ? (
        <Loader message="Loading analysis history..." />
      ) : filteredRecords.length === 0 ? (
        <EmptyState
          title="No Analysis History"
          description="Your analyzed GitHub repositories will appear here once you run an analysis."
          action={
            <button
              type="button"
              onClick={() => navigate("/analyze")}
              className="rounded-xl bg-[#2878C8] px-4 py-2 text-xs font-semibold text-white transition hover:bg-[#1f65ac]"
            >
              Analyze a Repository
            </button>
          }
        />
      ) : (
        <div className="space-y-3">
          {filteredRecords.map((item) => {
            const tags = extractTags(item.result);
            return (
              <div
                key={item.id}
                className="flex flex-col justify-between gap-4 rounded-2xl border border-slate-200 bg-white p-4 transition hover:border-[#2878C8]/40 sm:flex-row sm:items-center dark:border-slate-800 dark:bg-[#172338]"
              >
                <div className="flex items-center gap-3.5">
                  <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-[#173B57] text-white dark:bg-[#111C30]">
                    <FolderGit2 size={19} />
                  </div>

                  <div>
                    <h2 className="text-sm font-bold text-[#172B3A] dark:text-white">
                      {item.repoName || item.repoUrl}
                    </h2>
                    <p className="text-xs text-[#64748B] dark:text-slate-400">
                      Analyzed {formatDate(item.createdAt)} • {item.status || "COMPLETED"}
                    </p>
                  </div>
                </div>

                <div className="flex flex-wrap items-center gap-2.5">
                  <div className="flex flex-wrap gap-1.5">
                    {tags.map((tag) => (
                      <span
                        key={tag}
                        className="rounded-lg bg-[#F4F7FA] px-2.5 py-1 text-xs font-medium text-[#173B57] dark:bg-[#111C30] dark:text-slate-300"
                      >
                        {tag}
                      </span>
                    ))}
                  </div>

                  <button
                    type="button"
                    onClick={() =>
                      navigate("/architecture", {
                        state: { result: item.result, repoUrl: item.repoUrl }
                      })
                    }
                    className="inline-flex items-center gap-1.5 rounded-xl bg-[#2878C8] px-4 py-2 text-xs font-semibold text-white transition hover:bg-[#1f65ac]"
                  >
                    View Report
                    <ArrowRight size={14} />
                  </button>

                  <button
                    type="button"
                    onClick={() => handleDelete(item.id)}
                    aria-label="Delete analysis"
                    className="rounded-xl border border-slate-200 p-2 text-rose-600 transition hover:bg-rose-50 dark:border-slate-700 dark:text-rose-400 dark:hover:bg-rose-950/40"
                  >
                    <Trash2 size={15} />
                  </button>
                </div>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}

export default History;
