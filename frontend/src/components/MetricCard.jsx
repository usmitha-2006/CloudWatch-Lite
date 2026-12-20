import { statusTone } from '../utils/format.js';
import ThresholdMeter from './ThresholdMeter.jsx';

/** One resource (CPU, memory or disk): big reading, threshold-aware meter and a detail line. */
export default function MetricCard({ name, usagePercent, status, warning, critical, detail }) {
  const { tone, label } = statusTone(status);
  return (
    <section className="panel" aria-label={`${name} utilization`}>
      <div className="metric-top">
        <h2 className="metric-name">{name}</h2>
        <span className={`status-text tone-${tone}`}>{label}</span>
      </div>
      <div className="metric-value">
        {Number.isFinite(usagePercent) ? usagePercent.toFixed(1) : '–'}
        <small>%</small>
      </div>
      <ThresholdMeter label={name} value={usagePercent} warning={warning} critical={critical} tone={tone} />
      <p className="metric-detail">{detail}</p>
    </section>
  );
}
