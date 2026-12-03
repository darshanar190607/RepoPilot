import { useEffect, useState } from "react";
import { GitBranch, FolderGit, Clock, Activity } from "lucide-react";
import WelcomeBanner from "../components/dashboard/WelcomeBanner";
import StatCard from "../components/dashboard/StatCard";
import RecentAnalyses from "../components/dashboard/RecentAnalyses";
import RepositoryOverview from "../components/dashboard/RepositoryOverview";
import ActivityChart from "../components/dashboard/ActivityChart";
import QuickInsights from "../components/dashboard/QuickInsights";
import { getAnalysisHistory } from "../services/repositoryService";

function Dashboard() {
  const [history, setHistory] = useState([]);

  useEffect(() => {
    let active = true;
    getAnalysisHistory()
      .then((data) => {
        if (active && Array.isArray(data)) {
          setHistory(data);
        }
      })
      .catch(() => {
        // Fallback to demo counts if backend is offline
      });
    return () => {
      active = false;
    };
  }, []);

  const totalCount = history.length > 0 ? String(history.length) : "128";
  const completedCount =
    history.length > 0
      ? `${Math.round(
          (history.filter((h) => (h.status || "COMPLETED") === "COMPLETED").length /
            history.length) *
            100
        )}%`
      : "96%";

  const stats = [
    {
      title: "Repositories Analyzed",
      value: totalCount,
      description: "Total analyzed repositories",
      icon: GitBranch,
      trend: "+24%"
    },
    {
      title: "Projects Explored",
      value: totalCount,
      description: "Unique repositories",
      icon: FolderGit,
      trend: "+32%"
    },
    {
      title: "Average Analysis Time",
      value: "3.2s",
      description: "Average processing time",
      icon: Clock
    },
    {
      title: "Successful Analyses",
      value: completedCount,
      description: "Based on completed jobs",
      icon: Activity,
      trend: "+2%"
    }
  ];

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
        <RepositoryOverview />
        <ActivityChart />
      </section>

      <QuickInsights />
    </div>
  );
}

export default Dashboard;
