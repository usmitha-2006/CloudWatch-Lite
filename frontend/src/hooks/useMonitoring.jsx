import { createContext, useContext, useMemo } from 'react';
import { getAlerts, getCurrentMetrics } from '../api/monitoringApi.js';
import { REFRESH_MS } from '../config.js';
import { usePolling } from './usePolling.js';

const MonitoringContext = createContext(null);

/**
 * Polls live metrics and recent alerts every REFRESH_MS and shares them with the whole app,
 * so the sidebar badge, the header and the pages always show the same reading.
 */
export function MonitoringProvider({ children }) {
  const current = usePolling((signal) => getCurrentMetrics(signal), REFRESH_MS);
  const alerts = usePolling((signal) => getAlerts({ status: 'all', limit: 50 }, signal), REFRESH_MS);

  const value = useMemo(() => ({ current, alerts }), [current, alerts]);
  return <MonitoringContext.Provider value={value}>{children}</MonitoringContext.Provider>;
}

export function useMonitoring() {
  const context = useContext(MonitoringContext);
  if (!context) throw new Error('useMonitoring must be used inside <MonitoringProvider>');
  return context;
}
