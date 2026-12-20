import { getHistory } from '../api/monitoringApi.js';
import { usePolling } from './usePolling.js';

/** Usage history for the last `minutes`. Short ranges refresh every 3 s, long ones every 15 s. */
export function useHistory(minutes) {
  const interval = minutes <= 60 ? 3000 : 15000;
  return usePolling((signal) => getHistory(minutes, signal), interval, [minutes]);
}
