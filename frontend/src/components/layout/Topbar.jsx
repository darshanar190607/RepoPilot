import {
  Search,
  Sun,
  Moon,
  Bell,
  Menu,
  PanelLeftClose,
  PanelLeftOpen
} from "lucide-react";
import { useTheme } from "../../context/ThemeContext";

function Topbar({ onMenuClick, sidebarCollapsed, onToggleSidebar }) {
  const { theme, toggleTheme } = useTheme();

  return (
    <header className="flex h-20 items-center justify-between gap-4 border-b border-slate-200 bg-white px-4 sm:px-6 dark:border-slate-800 dark:bg-[#111C30]">
      <div className="flex flex-1 items-center gap-3">
        <button
          onClick={onMenuClick}
          aria-label="Open navigation menu"
          className="rounded-xl border border-slate-200 p-2 text-slate-600 hover:bg-slate-100 dark:border-slate-700 dark:text-slate-300 dark:hover:bg-slate-800 md:hidden"
        >
          <Menu size={20} />
        </button>

        <button
          type="button"
          onClick={onToggleSidebar}
          aria-label={sidebarCollapsed ? "Show sidebar" : "Hide sidebar"}
          title={sidebarCollapsed ? "Show sidebar" : "Hide sidebar for full-page view"}
          className="hidden rounded-xl border border-slate-200 p-2 text-slate-600 transition hover:bg-slate-100 dark:border-slate-700 dark:text-slate-300 dark:hover:bg-slate-800 md:inline-flex"
        >
          {sidebarCollapsed ? <PanelLeftOpen size={20} /> : <PanelLeftClose size={20} />}
        </button>

        <div className="flex max-w-xl flex-1 items-center gap-3 rounded-xl border border-slate-200 bg-[#F4F7FA]/60 px-4 py-2.5 dark:border-slate-700 dark:bg-[#172338]">
          <Search size={18} className="shrink-0 text-[#64748B] dark:text-slate-400" />
          <input
            placeholder="Search repositories... (e.g. facebook/react)"
            className="w-full bg-transparent text-sm text-[#172B3A] placeholder:text-[#64748B] outline-none dark:text-white dark:placeholder:text-slate-400"
          />
        </div>
      </div>

      <div className="flex items-center gap-3 sm:gap-4">
        <button
          onClick={toggleTheme}
          aria-label="Toggle theme"
          className="rounded-xl border border-slate-200 p-2.5 text-[#172B3A] transition hover:bg-slate-100 dark:border-slate-700 dark:text-slate-200 dark:hover:bg-slate-800"
        >
          {theme === "light" ? (
            <Moon size={19} />
          ) : (
            <Sun size={19} className="text-yellow-400" />
          )}
        </button>

        <button
          aria-label="Notifications"
          className="relative rounded-xl border border-slate-200 p-2.5 text-[#64748B] transition hover:bg-slate-100 dark:border-slate-700 dark:text-slate-300 dark:hover:bg-slate-800"
        >
          <Bell size={19} />
          <span className="absolute top-2 right-2 h-2 w-2 rounded-full bg-[#35A58A]" />
        </button>

        <div className="flex h-9 w-9 items-center justify-center rounded-full bg-[#2878C8] font-semibold text-white shadow-sm">
          D
        </div>
      </div>
    </header>
  );
}

export default Topbar;
