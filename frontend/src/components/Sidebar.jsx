import { NavLink } from 'react-router-dom';
import { useMonitoring } from '../hooks/useMonitoring.jsx';
import { AlertsIcon, LogoMark, MetricsIcon, OverviewIcon, SettingsIcon } from './Icons.jsx';

const LINKS = [
  { to: '/', label: 'Overview', Icon: OverviewIcon, end: true },
  { to: '/metrics', label: 'Metrics', Icon: MetricsIcon },
  { to: '/alerts', label: 'Alerts', Icon: AlertsIcon, badge: true },
  { to: '/settings', label: 'Settings', Icon: SettingsIcon },
];

export default function Sidebar() {
  const { current, alerts } = useMonitoring();
  const active = alerts.data?.alerts?.filter((a) => a.status === 'ACTIVE') ?? [];
  const hasCritical = active.some((a) => a.severity === 'CRITICAL');
  const host = current.data?.system?.hostname;

  return (
    <aside className="sidebar">
      <div className="brand">
        <LogoMark />
        <span>CloudWatch Lite</span>
      </div>
      <nav className="nav" aria-label="Main">
        {LINKS.map(({ to, label, Icon, end, badge }) => (
          <NavLink key={to} to={to} end={end} className="nav-link" title={label}>
            <Icon />
            <span>{label}</span>
            {badge && active.length > 0 && (
              <b className={`nav-badge ${hasCritical ? '' : 'warning'}`} aria-label={`${active.length} active alerts`}>
                {active.length}
              </b>
            )}
          </NavLink>
        ))}
      </nav>
      <div className="sidebar-footer">
        Monitoring
        <strong>{host ?? 'waiting for backend…'}</strong>
      </div>
    </aside>
  );
}
