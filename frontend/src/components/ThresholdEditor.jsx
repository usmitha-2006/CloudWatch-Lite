import { useState } from 'react';
import { updateThreshold } from '../api/monitoringApi.js';
import { METRIC_LABELS } from '../utils/format.js';

/** Returns an error message, or '' when the pair is valid. Mirrors the backend rules. */
export function validateThresholds(warning, critical) {
  if (!Number.isFinite(warning) || !Number.isFinite(critical)) return 'Enter both limits as numbers.';
  if (warning <= 0 || critical > 100) return 'Limits must be above 0 and at most 100.';
  if (warning >= critical) return 'The warning limit must be lower than the critical limit.';
  return '';
}

function ThresholdRow({ threshold, onSaved }) {
  const [warning, setWarning] = useState(String(threshold.warningPercent));
  const [critical, setCritical] = useState(String(threshold.criticalPercent));
  const [enabled, setEnabled] = useState(threshold.enabled);
  const [busy, setBusy] = useState(false);
  const [feedback, setFeedback] = useState({ kind: '', text: '' });

  const validation = validateThresholds(Number(warning), Number(critical));
  const label = METRIC_LABELS[threshold.metric] ?? threshold.metric;
  const dirty = Number(warning) !== threshold.warningPercent
    || Number(critical) !== threshold.criticalPercent
    || enabled !== threshold.enabled;

  async function save(event) {
    event.preventDefault();
    if (validation) return;
    setBusy(true);
    setFeedback({ kind: '', text: '' });
    try {
      const saved = await updateThreshold(threshold.metric, {
        warningPercent: Number(warning),
        criticalPercent: Number(critical),
        enabled,
      });
      onSaved(saved);
      setFeedback({ kind: 'success', text: 'Saved. New limits apply from the next reading.' });
    } catch (error) {
      const details = error.details?.length ? ` (${error.details.join('; ')})` : '';
      setFeedback({ kind: 'error', text: `${error.message}${details}` });
    } finally {
      setBusy(false);
    }
  }

  return (
    <form className="threshold-row" onSubmit={save} aria-label={`${label} thresholds`}>
      <h2 className="metric-name">{label}</h2>
      <label className="field">
        Warning at (%)
        <input type="number" min="0.1" max="100" step="0.1" value={warning}
          aria-invalid={Boolean(validation)} onChange={(e) => setWarning(e.target.value)} />
      </label>
      <label className="field">
        Critical at (%)
        <input type="number" min="0.1" max="100" step="0.1" value={critical}
          aria-invalid={Boolean(validation)} onChange={(e) => setCritical(e.target.value)} />
      </label>
      <label className="check">
        <input type="checkbox" checked={enabled} onChange={(e) => setEnabled(e.target.checked)} />
        Alerts on
      </label>
      <button type="submit" className="btn" disabled={busy || Boolean(validation) || !dirty}>
        {busy ? 'Saving…' : 'Save'}
      </button>
      <p className={`row-feedback ${validation && dirty ? 'error' : feedback.kind}`} role="status">
        {validation && dirty ? validation : feedback.text}
      </p>
    </form>
  );
}

export default function ThresholdEditor({ thresholds, onSaved }) {
  return (
    <div>
      {thresholds.map((t) => (
        <ThresholdRow key={t.metric} threshold={t} onSaved={onSaved} />
      ))}
    </div>
  );
}
