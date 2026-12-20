import { formatDateTime, timeAgo } from '../utils/format.js';

function duration(alert) {
  if (!alert.resolvedAt) return null;
  const seconds = Math.max(0, (Date.parse(alert.resolvedAt) - Date.parse(alert.triggeredAt)) / 1000);
  if (seconds < 90) return `lasted ${Math.round(seconds)}s`;
  if (seconds < 5400) return `lasted ${Math.round(seconds / 60)} min`;
  return `lasted ${(seconds / 3600).toFixed(1)} h`;
}

/** List of alerts. Active ones are filled dots, resolved ones are hollow. */
export default function AlertList({ alerts, emptyText = 'No alerts yet. They appear here when a resource crosses its limit.' }) {
  if (!alerts || alerts.length === 0) {
    return <p className="chart-empty">{emptyText}</p>;
  }
  return (
    <ul className="alert-list">
      {alerts.map((alert) => {
        const severity = alert.severity.toLowerCase();
        const active = alert.status === 'ACTIVE';
        return (
          <li key={alert.id} className={`alert-item ${active ? 'active' : 'resolved'}`}>
            <span className={`alert-dot ${severity}`} aria-hidden="true" />
            <span className="alert-message">{alert.message}</span>
            <span className={`alert-state ${active ? 'active' : 'resolved'} ${severity}`}>
              {active ? (alert.severity === 'CRITICAL' ? 'Critical, active' : 'Warning, active') : 'Resolved'}
            </span>
            <span className="alert-meta">
              {formatDateTime(alert.triggeredAt)} ({timeAgo(alert.triggeredAt)})
              {!active && ` · ${duration(alert)}`}
            </span>
          </li>
        );
      })}
    </ul>
  );
}
