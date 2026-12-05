import { useEffect, useState } from "react";
import { GitBranch, FolderGit, CheckCircle2, XCircle } from "lucide-react";
import WelcomeBanner from "../components/dashboard/WelcomeBanner";
import StatCard from "../components/dashboard/StatCard";
import RecentAnalyses from "../components/dashboard/RecentAnalyses";
import RepositoryOverview from "../components/dashboard/RepositoryOverview";
import ActivityChart from "../components/dashboard/ActivityChart";
import QuickInsights from "../components/dashboard/QuickInsights";
import { getAnalysisHistory } from "../services/repositoryService";

function Dashboard() {
  const [history, setHistory] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let active = true;
    getAnalysisHistory()
      .then((data) => {
        if (active && Array.isArray(data)) {
          setHistory(data);
        }
      })
      .catch(() => {})
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, []);

  const totalCount = history.length;
  const completedCount = history.filter(
    (h) => (h.status || "COMPLETED").toUpperCase() === "COMPLETED"
  ).length;
  const failedCount = history.filter(
    (h) => (h.status || "").toUpperCase() === "FAILED"
  ).length;
  const successRate =
    totalCount > 0 ? `${Math.round((completedCount / totalCount) * 100)}%` : "0%";

  const stats = [
    {
      title: "Repositories Analyzed",
      value: loading ? "..." : String(totalCount),
      description: "Total persisted analyses",
      icon: GitBranch
    },
    {
      title: "Completed Analyses",
      value: loading ? "..." : String(completedCount),
      description: "Successfully processed",
      icon: CheckCircle2
    },
    {
      title: "Failed Analyses",
      value: loading ? "..." : String(failedCount),
      description: "Errors encountered",
      icon: XCircle
    },
    {
      title: "Success Rate",
      value: loading ? "..." : successRate,
      description: "Based on persisted jobs",
      icon: FolderGit
    }
  ];

  const latestAnalysis = history.find((item) => item.result) || history[0] || null;

  return (
    <div className="space-y-6">
      <WelcomeBanner />

      <section className="grid gap-5 sm:grid-cols-2 xl:grid-cols-4">
        {stats.map((stat) => (
          <StatCard key={stat.title} {...stat} />
        ))}
      </section>

      <section className="grid gap-5 lg:grid-cols-3">
        <RecentAnalyses items={history} />
        <RepositoryOverview latestAnalysis={latestAnalysis} />
        <ActivityChart history={history} />
      </section>

      <QuickInsights history={history} />
    </div>
  );
}

export default Dashboard;
