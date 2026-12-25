import {
  ResponsiveContainer,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  Tooltip,
  CartesianGrid
} from "recharts";

export default function PerformanceCharts({ performance }) {
  if (!performance) return null;

  const chartData = [
    {
      metric: "Current (s)",
      value: Number(((performance.executionTimeMs || 0) / 1000).toFixed(2))
    },
    ...(performance.previousDurationMs != null
      ? [
          {
            metric: "Previous (s)",
            value: Number((performance.previousDurationMs / 1000).toFixed(2))
          }
        ]
      : [])
  ];

  return (
    <div className="grid gap-4 lg:grid-cols-2">
      <div className="rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-[#172338]">
        <div className="mb-4 flex items-center justify-between">
          <h3 className="text-sm font-semibold text-[#172B3A] dark:text-white">
            Execution Duration Comparison
          </h3>
          <span className="rounded-lg bg-blue-500/10 px-2.5 py-0.5 text-xs font-semibold text-[#2878C8]">
            Trend: {performance.trend || "BASELINE"}
          </span>
        </div>

        <div className="h-44 w-full">
          <ResponsiveContainer width="100%" height="100%">
            <BarChart data={chartData}>
              <CartesianGrid strokeDasharray="3 3" strokeOpacity={0.15} />
              <XAxis dataKey="metric" tick={{ fontSize: 12, fill: "#64748B" }} axisLine={false} tickLine={false} />
              <YAxis tick={{ fontSize: 12, fill: "#64748B" }} axisLine={false} tickLine={false} width={36} />
              <Tooltip />
              <Bar dataKey="value" fill="#2878C8" radius={[8, 8, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </div>
      </div>

      <div className="rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-[#172338]">
        <h3 className="mb-4 text-sm font-semibold text-[#172B3A] dark:text-white">
          Resource &amp; Slow Test Intelligence
        </h3>
        <div className="grid grid-cols-2 gap-3">
          <div className="rounded-xl bg-slate-50 p-3 dark:bg-[#0F172A]/60">
            <p className="text-xs text-slate-500 dark:text-slate-400">CPU Usage</p>
            <p className="mt-1 text-xl font-bold text-[#172B3A] dark:text-white">
              {performance.cpuPercent ?? 0}%
            </p>
          </div>
          <div className="rounded-xl bg-slate-50 p-3 dark:bg-[#0F172A]/60">
            <p className="text-xs text-slate-500 dark:text-slate-400">Memory Limit / Est.</p>
            <p className="mt-1 text-xl font-bold text-[#172B3A] dark:text-white">
              {performance.memoryMb ?? 0} MB
            </p>
          </div>
        </div>

        <div className="mt-4">
          <p className="text-xs font-semibold uppercase tracking-wider text-slate-500 dark:text-slate-400">
            Slow Tests (&ge; 1s)
          </p>
          {performance.slowTests?.length ? (
            <ul className="mt-2 space-y-1 text-xs text-slate-700 dark:text-slate-300">
              {performance.slowTests.map((t, idx) => (
                <li key={idx} className="font-mono">
                  • {t}
                </li>
              ))}
            </ul>
          ) : (
            <p className="mt-2 text-xs text-slate-500 dark:text-slate-400">
              No slow test suites exceeded the 1s threshold.
            </p>
          )}
        </div>
      </div>
    </div>
  );
}
