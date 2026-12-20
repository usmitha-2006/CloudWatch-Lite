/** Usage bar that shows where the warning and critical limits sit on the scale. */
export default function ThresholdMeter({ label, value, warning, critical, tone }) {
  const clamp = (n) => Math.min(100, Math.max(0, Number.isFinite(n) ? n : 0));
  const v = clamp(value);
  const w = clamp(warning);
  const c = clamp(critical);

  return (
    <div className="meter">
      <div
        className="meter-track"
        role="meter"
        aria-label={`${label} usage`}
        aria-valuemin={0}
        aria-valuemax={100}
        aria-valuenow={Math.round(v)}
        aria-valuetext={`${v.toFixed(1)} percent`}
        style={{ '--warn': `${w}%`, '--crit': `${c}%` }}
      >
        <div className={`meter-fill ${tone}`} style={{ width: `${v}%` }} />
      </div>
      <div className="meter-tick" style={{ left: `${w}%` }}><span>{w}%</span></div>
      <div className="meter-tick" style={{ left: `${c}%` }}><span>{c}%</span></div>
    </div>
  );
}
