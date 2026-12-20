import { formatUptime } from '../utils/format.js';

const COPY = {
  HEALTHY: { tone: 'ok', title: 'Healthy', fallback: 'CPU, memory and disk are all within their limits.' },
  WARNING: { tone: 'warning', title: 'Needs attention', fallback: '' },
  CRITICAL: { tone: 'critical', title: 'Critical', fallback: '' },
};

/** Overall server health with the reasons behind it and the key facts about the host. */
export default function HealthBand({ metrics }) {
  const status = metrics.health?.status ?? 'HEALTHY';
  const copy = COPY[status] ?? COPY.HEALTHY;
  const reasons = metrics.health?.reasons ?? [];
  const { system, cpu, disk } = metrics;

  return (
    <section className={`health-band ${copy.tone}`} aria-label="Server health">
      <div>
        <div className="health-state">{copy.title}</div>
        {reasons.length > 0 ? (
          <ul className="health-reasons">
            {reasons.map((r) => <li key={r}>{r}</li>)}
          </ul>
        ) : (
          <p className="health-reasons">{copy.fallback}</p>
        )}
      </div>
      <dl className="health-facts">
        <dt>Uptime</dt><dd>{formatUptime(metrics.uptimeSeconds)}</dd>
        <dt>System</dt><dd>{system.osName} {system.osVersion}</dd>
        <dt>Processor</dt><dd>{cpu.model} ({cpu.physicalCores} cores, {cpu.logicalCores} threads)</dd>
        <dt>Monitored disk</dt><dd>{disk.mount}</dd>
      </dl>
    </section>
  );
}
