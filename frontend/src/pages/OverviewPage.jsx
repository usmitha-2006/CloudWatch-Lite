import { useState } from 'react';
import { Link } from 'react-router-dom';
import AlertList from '../components/AlertList.jsx';
import HealthBand from '../components/HealthBand.jsx';
import HistoryChart, { SERIES } from '../components/HistoryChart.jsx';
import MetricCard from '../components/MetricCard.jsx';
import PageHeader from '../components/PageHeader.jsx';
import RangeTabs from '../components/RangeTabs.jsx';
import { ErrorState, LoadingState } from '../components/StateMessage.jsx';
import { useHistory } from '../hooks/useHistory.js';
import { useMonitoring } from '../hooks/useMonitoring.jsx';
import { formatBytes, timeAgo } from '../utils/format.js';

export default function OverviewPage() {
  const { current, alerts } = useMonitoring();
  const [minutes, setMinutes] = useState(15);
  const [hidden, setHidden] = useState({});
  const history = useHistory(minutes);

  const m = current.data;
  const visibleSeries = Object.values(SERIES).filter((s) => !hidden[s.key]);
  const toggle = (key) => setHidden((h) => ({ ...h, [key]: !h[key] }));

  return (
    <div className="page">
      <PageHeader
        title="Overview"
        subtitle={m ? `${m.system.hostname} · ${m.system.osName}` : 'Live status of this server'}
      />

      {current.error && m && (
        <div className="banner" role="alert">
          {current.error.message} Showing the last reading from {timeAgo(current.updatedAt)}.
        </div>
      )}

      {!m && current.loading && <LoadingState label="Waiting for the first reading…" />}
      {!m && current.error && !current.loading && (
        <ErrorState
          title={current.error.status === 503 ? 'Collecting the first reading' : 'Cannot reach the backend'}
          error={current.error}
          onRetry={current.refresh}
        />
      )}

      {m && (
        <>
          <HealthBand metrics={m} />

          <div className="grid-cards">
            <MetricCard
              name="CPU"
              usagePercent={m.cpu.usagePercent}
              status={m.cpu.status}
              warning={m.cpu.warningThreshold}
              critical={m.cpu.criticalThreshold}
              detail={`${m.cpu.logicalCores} logical ${m.cpu.logicalCores === 1 ? 'core' : 'cores'}`}
            />
            <MetricCard
              name="Memory"
              usagePercent={m.memory.usagePercent}
              status={m.memory.status}
              warning={m.memory.warningThreshold}
              critical={m.memory.criticalThreshold}
              detail={`${formatBytes(m.memory.usedBytes)} used of ${formatBytes(m.memory.totalBytes)}`}
            />
            <MetricCard
              name="Disk"
              usagePercent={m.disk.usagePercent}
              status={m.disk.status}
              warning={m.disk.warningThreshold}
              critical={m.disk.criticalThreshold}
              detail={`${formatBytes(m.disk.usedBytes)} used of ${formatBytes(m.disk.totalBytes)} on ${m.disk.mount}`}
            />
          </div>
        </>
      )}

      <section className="panel" aria-label="Usage history">
        <div className="panel-header">
          <h2>Usage history</h2>
          <RangeTabs minutes={minutes} onChange={setMinutes} />
        </div>
        <div className="series-toggles" style={{ marginBottom: 8 }}>
          {Object.values(SERIES).map((s) => (
            <button key={s.key} type="button" className="series-toggle" aria-pressed={!hidden[s.key]} onClick={() => toggle(s.key)}>
              <span className="swatch" style={{ background: s.color }} />
              {s.label}
            </button>
          ))}
        </div>
        {history.error && !history.data && <ErrorState title="History unavailable" error={history.error} onRetry={history.refresh} />}
        {history.data && <HistoryChart points={history.data.points} series={visibleSeries} />}
        {!history.data && !history.error && <p className="chart-empty">Loading history…</p>}
      </section>

      <section className="panel" aria-label="Recent alerts">
        <div className="panel-header">
          <h2>Recent alerts</h2>
          <Link to="/alerts" className="hint">View all alerts</Link>
        </div>
        {alerts.error && !alerts.data
          ? <ErrorState title="Alerts unavailable" error={alerts.error} onRetry={alerts.refresh} />
          : <AlertList alerts={alerts.data?.alerts?.slice(0, 5)} />}
      </section>
    </div>
  );
}
