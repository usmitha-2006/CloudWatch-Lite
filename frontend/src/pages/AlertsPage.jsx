import { useState } from 'react';
import AlertList from '../components/AlertList.jsx';
import PageHeader from '../components/PageHeader.jsx';
import { ErrorState, LoadingState } from '../components/StateMessage.jsx';
import { useMonitoring } from '../hooks/useMonitoring.jsx';

const FILTERS = [
  { id: 'all', label: 'All' },
  { id: 'active', label: 'Active' },
  { id: 'resolved', label: 'Resolved' },
];

export default function AlertsPage() {
  const { alerts } = useMonitoring();
  const [filter, setFilter] = useState('all');

  const all = alerts.data?.alerts ?? [];
  const shown = all.filter((a) => filter === 'all' || a.status.toLowerCase() === filter);
  const emptyText = filter === 'active'
    ? 'No active alerts. Every resource is within its limits.'
    : filter === 'resolved'
      ? 'No resolved alerts yet.'
      : undefined;

  return (
    <div className="page">
      <PageHeader title="Alerts" subtitle="An alert opens when usage crosses a limit and resolves when it drops back below." />
      <section className="panel" aria-label="Alert history">
        <div className="panel-header">
          <div className="segmented" role="group" aria-label="Filter alerts">
            {FILTERS.map((f) => (
              <button key={f.id} type="button" aria-pressed={filter === f.id} onClick={() => setFilter(f.id)}>{f.label}</button>
            ))}
          </div>
          <span className="hint">
            {alerts.data ? `${alerts.data.activeCount} active · showing the latest ${all.length}` : ''}
          </span>
        </div>
        {alerts.loading && !alerts.data && <LoadingState label="Loading alerts…" />}
        {alerts.error && !alerts.data && <ErrorState error={alerts.error} onRetry={alerts.refresh} />}
        {alerts.data && <AlertList alerts={shown} emptyText={emptyText} />}
      </section>
    </div>
  );
}
