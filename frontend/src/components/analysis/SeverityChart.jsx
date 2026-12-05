import {
  ResponsiveContainer,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  Tooltip,
  CartesianGrid
} from "recharts";

export default function SeverityChart({ findings = [] }) {
  if (!Array.isArray(findings) || findings.length === 0) return null;

  const counts = { CRITICAL: 0, HIGH: 0, MEDIUM: 0, LOW: 0 };
  findings.forEach((f) => {
    const key = (f.severity || "LOW").toUpperCase();
    if (key in counts) counts[key] += 1;
  });

  const data = Object.entries(counts).map(([severity, count]) => ({
    severity,
    count
  }));

  return (
    <div className="rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-[#172338]">
      <h3 className="mb-4 text-sm font-semibold text-[#172B3A] dark:text-white">
        Findings by Severity
      </h3>

      <div className="h-44 w-full">
        <ResponsiveContainer width="100%" height="100%">
          <BarChart data={data}>
            <CartesianGrid strokeDasharray="3 3" strokeOpacity={0.15} />
            <XAxis
              dataKey="severity"
              tick={{ fontSize: 11, fill: "#64748B" }}
              axisLine={false}
              tickLine={false}
            />
            <YAxis
              allowDecimals={false}
              tick={{ fontSize: 11, fill: "#64748B" }}
              axisLine={false}
              tickLine={false}
              width={24}
            />
            <Tooltip />
            <Bar dataKey="count" fill="#2878C8" radius={[8, 8, 0, 0]} />
          </BarChart>
        </ResponsiveContainer>
      </div>
    </div>
  );
}
