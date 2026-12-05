import { useState } from "react";
import { Sun, Moon, Monitor, Server, Bell, Info, Check } from "lucide-react";
import { useTheme } from "../context/ThemeContext";
import BackendStatus from "../components/BackendStatus";

const SECTIONS = [
  { id: "appearance", label: "Appearance", icon: Sun },
  { id: "api", label: "API Configuration", icon: Server },
  { id: "notifications", label: "Notifications", icon: Bell },
  { id: "about", label: "About", icon: Info }
];

function Settings() {
  const { theme, setTheme } = useTheme();
  const [activeSection, setActiveSection] = useState("appearance");
  const [language, setLanguage] = useState("English");
  const [autoSave, setAutoSave] = useState(true);
  const [saved, setSaved] = useState(false);

  const handleSave = () => {
    setSaved(true);
    setTimeout(() => setSaved(false), 2000);
  };

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-3xl font-bold text-[#172B3A] dark:text-white">
          Settings
        </h1>
        <p className="mt-1 text-sm text-[#64748B] dark:text-slate-400">
          Personalize your RepoMind experience
        </p>
      </div>

      <div className="grid gap-6 lg:grid-cols-12">
        {/* Left Navigation */}
        <div className="space-y-1.5 rounded-2xl border border-slate-200 bg-white p-3 lg:col-span-3 dark:border-slate-800 dark:bg-[#172338]">
          {SECTIONS.map((section) => {
            const Icon = section.icon;
            const active = activeSection === section.id;

            return (
              <button
                key={section.id}
                type="button"
                onClick={() => setActiveSection(section.id)}
                className={`flex w-full items-center gap-2.5 rounded-xl px-3.5 py-2.5 text-left text-xs font-semibold transition ${
                  active
                    ? "bg-blue-50 text-[#2878C8] dark:bg-blue-950/60 dark:text-blue-300"
                    : "text-[#64748B] hover:bg-slate-50 hover:text-[#172B3A] dark:text-slate-400 dark:hover:bg-slate-800 dark:hover:text-white"
                }`}
              >
                <Icon size={16} />
                {section.label}
              </button>
            );
          })}
        </div>

        {/* Right Panel */}
        <div className="rounded-2xl border border-slate-200 bg-white p-6 lg:col-span-9 dark:border-slate-800 dark:bg-[#172338]">
          {activeSection === "appearance" && (
            <div className="space-y-6">
              <div>
                <h2 className="text-lg font-bold text-[#172B3A] dark:text-white">
                  Appearance Settings
                </h2>
                <p className="text-xs text-[#64748B] dark:text-slate-400">
                  Choose your preferred theme and appearance
                </p>
              </div>

              <div className="grid gap-4 sm:grid-cols-3">
                <button
                  type="button"
                  onClick={() => setTheme("light")}
                  className={`flex flex-col items-center rounded-2xl border p-4 text-center transition ${
                    theme === "light"
                      ? "border-[#2878C8] bg-blue-50/60 ring-2 ring-[#2878C8]/20 dark:bg-blue-950/30"
                      : "border-slate-200 hover:border-slate-300 dark:border-slate-700"
                  }`}
                >
                  <Sun size={22} className="mb-2 text-amber-500" />
                  <p className="text-sm font-semibold text-[#172B3A] dark:text-white">
                    Light
                  </p>
                  <p className="text-xs text-[#64748B] dark:text-slate-400">
                    Clean & Bright
                  </p>
                </button>

                <button
                  type="button"
                  onClick={() => setTheme("dark")}
                  className={`flex flex-col items-center rounded-2xl border p-4 text-center transition ${
                    theme === "dark"
                      ? "border-[#2878C8] bg-blue-50/60 ring-2 ring-[#2878C8]/20 dark:bg-blue-950/40"
                      : "border-slate-200 hover:border-slate-300 dark:border-slate-700"
                  }`}
                >
                  <Moon size={22} className="mb-2 text-[#2878C8]" />
                  <p className="text-sm font-semibold text-[#172B3A] dark:text-white">
                    Dark
                  </p>
                  <p className="text-xs text-[#64748B] dark:text-slate-400">
                    Easy on Eyes
                  </p>
                </button>

                <button
                  type="button"
                  onClick={() => {
                    const prefersDark = window.matchMedia(
                      "(prefers-color-scheme: dark)"
                    ).matches;
                    setTheme(prefersDark ? "dark" : "light");
                  }}
                  className="flex flex-col items-center rounded-2xl border border-slate-200 p-4 text-center transition hover:border-slate-300 dark:border-slate-700"
                >
                  <Monitor size={22} className="mb-2 text-[#64748B]" />
                  <p className="text-sm font-semibold text-[#172B3A] dark:text-white">
                    System
                  </p>
                  <p className="text-xs text-[#64748B] dark:text-slate-400">
                    Follow Device
                  </p>
                </button>
              </div>

              <div className="space-y-2">
                <label className="block text-xs font-semibold text-[#172B3A] dark:text-slate-200">
                  Language
                </label>
                <select
                  value={language}
                  onChange={(e) => setLanguage(e.target.value)}
                  className="w-full rounded-xl border border-slate-200 bg-[#F4F7FA]/60 px-3.5 py-2.5 text-sm text-[#172B3A] outline-none dark:border-slate-700 dark:bg-[#111C30] dark:text-white"
                >
                  <option value="English">English</option>
                  <option value="Spanish">Spanish</option>
                  <option value="German">German</option>
                </select>
              </div>

              <div className="flex items-center justify-between rounded-xl border border-slate-200 px-4 py-3 dark:border-slate-700">
                <div>
                  <p className="text-sm font-semibold text-[#172B3A] dark:text-white">
                    Enable Auto Save
                  </p>
                  <p className="text-xs text-[#64748B] dark:text-slate-400">
                    Automatically save analysis preferences locally
                  </p>
                </div>

                <input
                  type="checkbox"
                  checked={autoSave}
                  onChange={(e) => setAutoSave(e.target.checked)}
                  className="h-4 w-4 accent-[#2878C8]"
                />
              </div>

              <div className="flex items-center gap-3">
                <button
                  type="button"
                  onClick={handleSave}
                  className="inline-flex items-center gap-2 rounded-xl bg-[#2878C8] px-5 py-2.5 text-xs font-semibold text-white transition hover:bg-[#1f65ac]"
                >
                  {saved ? (
                    <>
                      <Check size={14} />
                      Saved
                    </>
                  ) : (
                    "Save Changes"
                  )}
                </button>
              </div>
            </div>
          )}

          {activeSection === "api" && (
            <div className="space-y-3">
              <h2 className="text-lg font-bold text-[#172B3A] dark:text-white">
                API Configuration
              </h2>
              <p className="text-xs text-[#64748B] dark:text-slate-400">
                Backend endpoint configured via <code className="font-mono">VITE_API_BASE_URL</code>:
              </p>
              <div className="rounded-xl border border-slate-200 bg-[#F4F7FA] px-4 py-3 font-mono text-xs text-[#173B57] dark:border-slate-700 dark:bg-[#111C30] dark:text-blue-300">
                {import.meta.env.VITE_API_BASE_URL || "/api/v1"}
              </div>
              <BackendStatus />
            </div>
          )}

          {activeSection === "notifications" && (
            <div className="space-y-2">
              <h2 className="text-lg font-bold text-[#172B3A] dark:text-white">
                Notifications
              </h2>
              <p className="text-xs text-[#64748B] dark:text-slate-400">
                Receive alerts when repository analyses and live previews finish.
              </p>
            </div>
          )}

          {activeSection === "about" && (
            <div className="space-y-2">
              <h2 className="text-lg font-bold text-[#172B3A] dark:text-white">
                About RepoMind
              </h2>
              <p className="text-xs text-[#64748B] dark:text-slate-400">
                RepoMind is an AI-powered GitHub repository analyzer, architecture visualizer, and live preview platform.
              </p>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}

export default Settings;
