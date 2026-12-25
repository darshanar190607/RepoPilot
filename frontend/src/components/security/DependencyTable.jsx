export default function DependencyTable({ dependencies = [] }) {
  if (!dependencies.length) {
    return (
      <div className="rounded-2xl border border-slate-200 bg-white p-8 text-center text-sm text-slate-500 dark:border-slate-800 dark:bg-[#172338] dark:text-slate-400">
        No supported dependency manifests (package.json, package-lock.json, pom.xml, requirements.txt) were detected.
      </div>
    );
  }

  return (
    <div className="overflow-hidden rounded-2xl border border-slate-200 bg-white dark:border-slate-800 dark:bg-[#172338]">
      <div className="overflow-x-auto">
        <table className="w-full text-left text-sm">
          <thead className="border-b border-slate-200 bg-slate-50 text-xs uppercase tracking-wider text-slate-500 dark:border-slate-800 dark:bg-[#0F172A]/60 dark:text-slate-400">
            <tr>
              <th className="px-4 py-3">Package</th>
              <th className="px-4 py-3">Version</th>
              <th className="px-4 py-3">Ecosystem</th>
              <th className="px-4 py-3">Severity</th>
              <th className="px-4 py-3">Status</th>
              <th className="px-4 py-3">Advisory</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-200 dark:divide-slate-800">
            {dependencies.map((dep, idx) => {
              const vulnerable = dep.status === "VULNERABLE";
              return (
                <tr key={`${dep.packageName}-${dep.version}-${idx}`} className="hover:bg-slate-50 dark:hover:bg-slate-800/40">
                  <td className="px-4 py-3 font-medium text-[#172B3A] dark:text-white">
                    {dep.packageName}
                  </td>
                  <td className="px-4 py-3 font-mono text-xs text-slate-600 dark:text-slate-300">
                    {dep.version}
                  </td>
                  <td className="px-4 py-3 text-xs text-slate-500 dark:text-slate-400">
                    {dep.ecosystem}
                  </td>
                  <td className="px-4 py-3 text-xs font-semibold">
                    {dep.severity}
                  </td>
                  <td className="px-4 py-3">
                    <span
                      className={`inline-block rounded-lg px-2.5 py-0.5 text-xs font-bold ${
                        vulnerable
                          ? "bg-red-500/15 text-red-600 dark:text-red-400"
                          : "bg-emerald-500/15 text-emerald-600 dark:text-emerald-400"
                      }`}
                    >
                      {vulnerable ? "Vulnerable" : dep.status === "SAFE" ? "No known match" : dep.status}
                    </span>
                  </td>
                  <td className="px-4 py-3 font-mono text-xs text-slate-500 dark:text-slate-400">
                    {dep.advisoryId || "—"}
                  </td>
                </tr>
              );
            })}
          </tbody>
        </table>
      </div>
    </div>
  );
}
