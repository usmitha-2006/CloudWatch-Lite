import { HISTORY_RANGES } from '../config.js';

export default function RangeTabs({ minutes, onChange }) {
  return (
    <div className="segmented" role="group" aria-label="History range">
      {HISTORY_RANGES.map((r) => (
        <button key={r.minutes} type="button" aria-pressed={minutes === r.minutes} onClick={() => onChange(r.minutes)}>
          {r.label}
        </button>
      ))}
    </div>
  );
}
