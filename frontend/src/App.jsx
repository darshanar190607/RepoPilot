import { Routes, Route, Navigate } from "react-router-dom";

import MainLayout from "./components/layout/MainLayout";

import Dashboard from "./pages/Dashboard";
import Analyze from "./pages/Analyze";
import LivePreviewPage from "./pages/LivePreviewPage";
import History from "./pages/History";
import Architecture from "./pages/Architecture";
import SecurityDashboard from "./pages/SecurityDashboard";
import TestingCenter from "./pages/TestingCenter";
import Settings from "./pages/Settings";
import RepositoryWorkspace from "./pages/RepositoryWorkspace";

function App() {
  return (
    <Routes>
      <Route path="/" element={<MainLayout />}>
        <Route index element={<Dashboard />} />
        <Route path="analyze" element={<Analyze />} />
        <Route path="live-preview" element={<LivePreviewPage />} />
        <Route path="history" element={<History />} />
        <Route path="architecture" element={<Architecture />} />
        <Route path="security" element={<SecurityDashboard />} />
        <Route path="testing" element={<TestingCenter />} />
        <Route path="settings" element={<Settings />} />
        <Route path="workspace/:owner/:repo" element={<RepositoryWorkspace />} />
      </Route>

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}

export default App;
