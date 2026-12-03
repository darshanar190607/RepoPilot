import {
  ResponsiveContainer,
  AreaChart,
  Area,
  XAxis,
  YAxis,
  Tooltip,
  CartesianGrid
} from "recharts";

const activityData = [
  { date: "Nov 4", analyses: 32 },
  { date: "Nov 9", analyses: 29 },
  { date: "Nov 14", analyses: 41 },
  { date: "Nov 19", analyses: 54 },
  { date: "Nov 24", analyses: 62 },
  { date: "Nov 29", analyses: 68 }
];

function ActivityChart() {
  return (
    <div className="rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-[#172338]">
      <div className="mb-4 flex items-center justify-between">
        <div>
          <h3 className="text-base font-semibold text-[#172B3A] dark:text-white">
            Repository Activity
          </h3>
          <p className="text-xs text-[#64748B] dark:text-slate-400">
            Last 30 Days
          </p>
        </div>

        <span className="rounded-lg bg-blue-50 px-2.5 py-1 text-xs font-medium text-[#2878C8] dark:bg-blue-950/60 dark:text-blue-300">
          +24%
        </span>
      </div>

      <div className="h-52 w-full">
        <ResponsiveContainer width="100%" height="100%">
          <AreaChart data={activityData}>
            <defs>
              <linearGradient id="repoMindBlue" x1="0" y1="0" x2="0" y2="1">
                <stop offset="5%" stopColor="#2878C8" stopOpacity={0.35} />
                <stop offset="95%" stopColor="#2878C8" stopOpacity={0} />
              </linearGradient>
            </defs>
            <CartesianGrid strokeDasharray="3 3" strokeOpacity={0.15} />
            <XAxis
              dataKey="date"
              tick={{ fontSize: 11, fill: "#64748B" }}
              axisLine={false}
              tickLine={false}
            />
            <YAxis
              tick={{ fontSize: 11, fill: "#64748B" }}
              axisLine={false}
              tickLine={false}
              width={28}
            />
            <Tooltip
              contentStyle={{
                borderRadius: "12px",
                border: "1px solid #e2e8f0",
                fontSize: "12px"
              }}
            />
            <Area
              type="monotone"
              dataKey="analyses"
              stroke="#2878C8"
              strokeWidth={2.5}
              fillOpacity={1}
              fill="url(#repoMindBlue)"
            />
          </AreaChart>
        </ResponsiveContainer>
      </div>
    </div>
  );
}

export default ActivityChart;
