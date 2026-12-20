import {
  CartesianGrid, Line, LineChart, ReferenceLine, ResponsiveContainer, Tooltip, XAxis, YAxis,
} from 'recharts';
import { formatClock } from '../utils/format.js';

export const SERIES = {
  cpuPercent: { key: 'cpuPercent', label: 'CPU', color: 'var(--series-cpu)' },
  memoryPercent: { key: 'memoryPercent', label: 'Memory', color: 'var(--series-memory)' },
  diskPercent: { key: 'diskPercent', label: 'Disk', color: 'var(--series-disk)' },
};

const AXIS = { stroke: '#62759a', fontSize: 12 };

/** Line chart of usage over time. `thresholds` ({warning, critical}) draws the limits for single-series charts. */
export default function HistoryChart({ points, series, thresholds, tall = false }) {
  if (!points || points.length < 2) {
    return (
      <div className="chart-empty">
        <p>History appears here after a few readings have been stored.</p>
      </div>
    );
  }
  const spanMs = Date.parse(points[points.length - 1].timestamp) - Date.parse(points[0].timestamp);
  const long = points.length > 1 && Date.parse(points[points.length - 1].timestamp) - Date.parse(points[0].timestamp) > 12 * 3600 * 1000;

  return (
    <div className={`chart-box ${tall ? 'tall' : ''}`}>
      <ResponsiveContainer width="100%" height="100%">
        <LineChart data={points} margin={{ top: 8, right: 12, bottom: 0, left: -12 }}>
          <CartesianGrid stroke="#1f2d49" vertical={false} />
          <XAxis
            dataKey="timestamp"
            tickFormatter={(t) => (long ? new Date(t).toLocaleString([], { weekday: 'short', hour: '2-digit', minute: '2-digit' }) : formatClock(t, spanMs < 30 * 60 * 1000))}
            minTickGap={48}
            {...AXIS}
          />
          <YAxis domain={[0, 100]} tickFormatter={(v) => `${v}%`} width={52} {...AXIS} />
          <Tooltip
            contentStyle={{ background: '#16223a', border: '1px solid #2b3c5e', borderRadius: 6, color: '#e8eef8' }}
            labelStyle={{ color: '#93a4c3' }}
            labelFormatter={(t) => new Date(t).toLocaleString()}
            formatter={(value, name) => [`${Number(value).toFixed(1)}%`, name]}
          />
          {thresholds && (
            <>
              <ReferenceLine y={thresholds.warning} stroke="#f0b34a" strokeDasharray="4 4" />
              <ReferenceLine y={thresholds.critical} stroke="#f2706b" strokeDasharray="4 4" />
            </>
          )}
          {series.map((s) => (
            <Line
              key={s.key}
              type="monotone"
              dataKey={s.key}
              name={s.label}
              stroke={s.color}
              strokeWidth={2}
              dot={false}
              isAnimationActive={false}
            />
          ))}
        </LineChart>
      </ResponsiveContainer>
    </div>
  );
}
