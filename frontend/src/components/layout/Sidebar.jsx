import { NavLink } from "react-router-dom";
import {
  Home,
  Search,
  MonitorPlay,
  History,
  Network,
  ShieldAlert,
  FlaskConical,
  Settings,
  Code2,
  ArrowRight,
  ChevronDown,
  X
} from "lucide-react";

const navigation = [
  { name: "Home", path: "/", icon: Home },
  { name: "Analyze", path: "/analyze", icon: Search },
  { name: "Live Preview", path: "/live-preview", icon: MonitorPlay },
  { name: "History", path: "/history", icon: History },
  { name: "Architecture", path: "/architecture", icon: Network },
  { name: "Security", path: "/security", icon: ShieldAlert },
  { name: "Testing", path: "/testing", icon: FlaskConical },
  { name: "Settings", path: "/settings", icon: Settings }
];

function SidebarContent({ onClose }) {
  return (
    <div className="flex h-full flex-col text-slate-200">
      <div className="mb-8 flex items-center justify-between">
        <div className="flex items-center gap-2.5 text-2xl font-bold">
          <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-[#2878C8] text-white shadow-sm">
            <Code2 size={20} />
          </div>
          <span className="text-white">
            Repo<span className="text-[#60A5FA]">Mind</span>
          </span>
        </div>

        {onClose && (
          <button
            onClick={onClose}
            aria-label="Close navigation menu"
            className="rounded-lg p-1.5 text-slate-400 hover:bg-slate-800 md:hidden"
          >
            <X size={20} />
          </button>
        )}
      </div>

      <nav className="flex-1 space-y-1.5">
        {navigation.map((item) => {
          const Icon = item.icon;

          return (
            <NavLink
              key={item.path}
              to={item.path}
              end={item.path === "/"}
              onClick={onClose}
              className={({ isActive }) =>
                `flex items-center gap-3 rounded-xl px-4 py-3 text-sm font-medium transition ${
                  isActive
                    ? "bg-[#2878C8] text-white shadow-md shadow-blue-950/40"
                    : "text-slate-300 hover:bg-white/10 hover:text-white"
                }`
              }
            >
              <Icon size={19} />
              {item.name}
            </NavLink>
          );
        })}
      </nav>

      <div className="mt-6 rounded-2xl border border-blue-400/20 bg-gradient-to-br from-[#173B57] to-[#11253E] p-4">
        <p className="text-sm font-semibold text-white">
          Build Smarter with RepoMind
        </p>
        <p className="mt-1 text-xs leading-relaxed text-slate-300">
          Unlock deep AI insights and architecture maps.
        </p>
        <button
          type="button"
          className="mt-3 inline-flex w-full items-center justify-center gap-1.5 rounded-xl bg-[#2878C8] px-3 py-2 text-xs font-semibold text-white transition hover:bg-[#1f65ac]"
        >
          Upgrade
          <ArrowRight size={14} />
        </button>
      </div>

      <div className="mt-4 flex items-center justify-between rounded-xl border border-white/10 bg-white/5 px-3 py-2.5">
        <div className="flex items-center gap-2.5">
          <div className="flex h-8 w-8 items-center justify-center rounded-full bg-[#2878C8] text-xs font-bold text-white">
            D
          </div>
          <div>
            <p className="text-xs font-semibold text-white">Darshan AR</p>
            <p className="text-[11px] text-slate-400">Student</p>
          </div>
        </div>
        <ChevronDown size={15} className="text-slate-400" />
      </div>
    </div>
  );
}

function Sidebar({ mobileOpen, collapsed, onClose }) {
  return (
    <>
      {!collapsed && (
        <aside className="hidden w-64 shrink-0 border-r border-slate-800 bg-[#0F172A] p-5 md:flex md:flex-col">
          <SidebarContent />
        </aside>
      )}

      {mobileOpen && (
        <div className="fixed inset-0 z-50 flex md:hidden">
          <div
            className="fixed inset-0 bg-slate-950/60 backdrop-blur-xs"
            onClick={onClose}
          />
          <aside className="relative z-10 flex w-64 flex-col border-r border-slate-800 bg-[#0F172A] p-5">
            <SidebarContent onClose={onClose} />
          </aside>
        </div>
      )}
    </>
  );
}

export default Sidebar;
