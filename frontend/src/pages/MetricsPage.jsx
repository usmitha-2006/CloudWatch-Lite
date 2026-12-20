import { useState } from 'react';
import HistoryChart, { SERIES } from '../components/HistoryChart.jsx';
import PageHeader from '../components/PageHeader.jsx';
import RangeTabs from '../components/RangeTabs.jsx';
import { ErrorState } from '../components/StateMessage.jsx';
import { useHistory } from '../hooks/useHistory.js';
import { useMonitoring } from '../hooks/useMonitoring.jsx';

const PANELS = [
  { series: SERIES.cpuPercent, title: 'CPU usage', thresholdKey: 'cpu' },
  { series: SERIES.memoryPercent, title: 'Memory usage', thresholdKey: 'memory' },
  { series: SERIES.diskPercent, title: 'Disk usage', thresholdKey: 'disk' },
];

export default function MetricsPage() {
  const { current } = useMonitoring();
  const [minutes, setMinutes] = useState(60);
  const history = useHistory(minutes);
  const m = current.data;

  return (
    <div className="page">
      <PageHeader title="Metrics" subtitle="Stored history, averaged into buckets. Dashed lines mark the warning and critical limits." />
      <div>
        <RangeTabs minutes={minutes} onChange={setMinutes} />
      </div>
      {history.error && !history.data && <ErrorState title="History unavailable" error={history.error} onRetry={history.refresh} />}
      {PANELS.map(({ series, title, thresholdKey }) => (
        <section key={series.key} className="panel" aria-label={title}>
          <div className="panel-header">
            <h2>{title}</h2>
            {history.data && (
              <span className="hint">one point = {history.data.bucketSeconds}s average</span>
            )}
          </div>
          {history.data
            ? (
              <HistoryChart
                points={history.data.points}
                series={[series]}
                thresholds={m ? { warning: m[thresholdKey].warningThreshold, critical: m[thresholdKey].criticalThreshold } : undefined}
              />
            )
            : !history.error && <p className="chart-empty">Loading history…</p>}
        </section>
      ))}
    </div>
  );
}
