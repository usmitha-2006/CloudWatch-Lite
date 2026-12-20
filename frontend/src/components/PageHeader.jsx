import { useEffect, useState } from 'react';
import { useMonitoring } from '../hooks/useMonitoring.jsx';
import { timeAgo } from '../utils/format.js';

/** Title row with the live indicator ("Live, updated 2s ago" or "Connection lost"). */
export default function PageHeader({ title, subtitle }) {
  const { current } = useMonitoring();
  const [now, setNow] = useState(Date.now());

  useEffect(() => {
    const id = setInterval(() => setNow(Date.now()), 1000);
    return () => clearInterval(id);
  }, []);

  const offline = Boolean(current.error) && current.error.status !== 503;
  const text = offline
    ? `Connection lost${current.updatedAt ? ` · last update ${timeAgo(current.updatedAt, now)}` : ''}`
    : current.updatedAt
      ? `Live · updated ${timeAgo(current.updatedAt, now)}`
      : 'Connecting…';

  return (
    <header className="page-header">
      <div>
        <h1>{title}</h1>
        {subtitle && <p>{subtitle}</p>}
      </div>
      <div className={`live ${offline ? 'offline' : ''}`} role="status">
        <span className="live-dot" aria-hidden="true" />
        {text}
      </div>
    </header>
  );
}
