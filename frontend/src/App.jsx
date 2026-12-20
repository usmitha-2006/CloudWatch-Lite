import { Route, Routes } from 'react-router-dom';
import Sidebar from './components/Sidebar.jsx';
import { MonitoringProvider } from './hooks/useMonitoring.jsx';
import AlertsPage from './pages/AlertsPage.jsx';
import MetricsPage from './pages/MetricsPage.jsx';
import OverviewPage from './pages/OverviewPage.jsx';
import SettingsPage from './pages/SettingsPage.jsx';

export default function App() {
  return (
    <MonitoringProvider>
      <div className="app">
        <Sidebar />
        <main className="main">
          <Routes>
            <Route path="/" element={<OverviewPage />} />
            <Route path="/metrics" element={<MetricsPage />} />
            <Route path="/alerts" element={<AlertsPage />} />
            <Route path="/settings" element={<SettingsPage />} />
            <Route path="*" element={<OverviewPage />} />
          </Routes>
        </main>
      </div>
    </MonitoringProvider>
  );
}
