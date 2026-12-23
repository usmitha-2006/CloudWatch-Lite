
import { useEffect, useState } from 'react';
import { useMonitoring } from '../hooks/useMonitoring.jsx';
import { timeAgo } from '../utils/format.js';

export default function PageHeader({ title, subtitle }) {
  const { current, health } = useMonitoring();
  const [now, setNow] = useState(Date.now());

  useEffect(() => {
    const id = setInterval(() => setNow(Date.now()), 1000);
    return () => clearInterval(id);
  }, []);

  const collector = health.data?.collector;
  const lastSampleAt = health.data?.lastSampleAt;

  let status;
  let text;

  if (health.error) {
    status = 'offline';
    text = 'Connection lost';
  } else if (collector === 'STALE') {
    status = 'stale';
    text = lastSampleAt
      ? `Stale · last update ${timeAgo(lastSampleAt, now)}`
      : 'Stale · no recent metrics';
  } else if (collector === 'UP') {
    status = 'live';
    text = lastSampleAt
      ? `Live · updated ${timeAgo(lastSampleAt, now)}`
      : 'Live';
  } else {
    status = 'connecting';
    text = 'Connecting…';
  }

  return (
    <header className="page-header">
      <div>
        <h1>{title}</h1>
        {subtitle && <p>{subtitle}</p>}
      </div>
      <div className={`live ${status}`} role="status">
        <span className="live-dot" aria-hidden="true" />
        {text}
      </div>
    </header>
  );
}
