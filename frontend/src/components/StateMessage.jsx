/** Loading / error / empty blocks shared by all pages. */
export function ErrorState({ title = 'Could not load data', error, onRetry }) {
  return (
    <div className="state-message error" role="alert">
      <h2>{title}</h2>
      <p>{error?.message ?? 'Something went wrong.'}</p>
      {onRetry && (
        <p>
          <button type="button" className="btn" onClick={onRetry}>Try again</button>
        </p>
      )}
    </div>
  );
}

export function LoadingState({ label = 'Loading…' }) {
  return (
    <div className="skeleton" role="status" aria-label={label}>
      <p style={{ padding: 20, color: 'var(--text-muted)' }}>{label}</p>
    </div>
  );
}
