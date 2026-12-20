import { useEffect, useState } from 'react';
import { getThresholds } from '../api/monitoringApi.js';
import PageHeader from '../components/PageHeader.jsx';
import { ErrorState, LoadingState } from '../components/StateMessage.jsx';
import ThresholdEditor from '../components/ThresholdEditor.jsx';

export default function SettingsPage() {
  const [thresholds, setThresholds] = useState(null);
  const [error, setError] = useState(null);

  const load = () => {
    setError(null);
    getThresholds().then(setThresholds).catch(setError);
  };
  useEffect(load, []);

  const handleSaved = (saved) =>
    setThresholds((list) => list.map((t) => (t.metric === saved.metric ? saved : t)));

  return (
    <div className="page">
      <PageHeader title="Settings" subtitle="Alert limits are stored in the database and apply from the next reading." />
      <section className="panel" aria-label="Alert thresholds">
        <div className="panel-header">
          <h2>Alert thresholds</h2>
          <span className="hint">Usage at or above a limit opens an alert</span>
        </div>
        {error && <ErrorState error={error} onRetry={load} />}
        {!thresholds && !error && <LoadingState label="Loading thresholds…" />}
        {thresholds && <ThresholdEditor thresholds={thresholds} onSaved={handleSaved} />}
      </section>
    </div>
  );
}
