
import { createContext, useContext, useMemo } from 'react';
import { getAlerts, getCurrentMetrics, getHealth } from '../api/monitoringApi.js';
import { REFRESH_MS } from '../config.js';
import { usePolling } from './usePolling.js';

const MonitoringContext = createContext(null);

export function MonitoringProvider({ children }) {
  const current = usePolling((signal) => getCurrentMetrics(signal), REFRESH_MS);
  const alerts = usePolling((signal) => getAlerts({ status: 'all', limit: 50 }, signal), REFRESH_MS);
  const health = usePolling((signal) => getHealth(signal), REFRESH_MS);

  const value = useMemo(
    () => ({ current, alerts, health }),
    [current, alerts, health]
  );

  return (
    <MonitoringContext.Provider value={value}>
      {children}
    </MonitoringContext.Provider>
  );
}

export function useMonitoring() {
  const context = useContext(MonitoringContext);
  if (!context) throw new Error('useMonitoring must be used inside &lt;MonitoringProvider&gt;');
  return context;
}
