import { useCallback, useEffect, useRef, useState } from 'react';

/**
 * Calls fetcher(signal) now and then every intervalMs.
 *  - never overlaps two requests,
 *  - pauses while the browser tab is hidden and refreshes as soon as it is visible again,
 *  - keeps the last good data when a refresh fails (and exposes the error),
 *  - restarts when `deps` change (for example a different history range).
 */
export function usePolling(fetcher, intervalMs, deps = []) {
  const [state, setState] = useState({ data: null, error: null, loading: true, updatedAt: null });
  const fetcherRef = useRef(fetcher);
  fetcherRef.current = fetcher;
  const refreshRef = useRef(() => {});

  useEffect(() => {
    let cancelled = false;
    let timer = null;
    let controller = null;
    let inFlight = false;

    setState((prev) => ({ ...prev, loading: true }));

    const run = async () => {
      if (cancelled || inFlight) return;
      inFlight = true;
      controller = new AbortController();
      try {
        const data = await fetcherRef.current(controller.signal);
        if (!cancelled) setState({ data, error: null, loading: false, updatedAt: Date.now() });
      } catch (error) {
        if (!cancelled && error?.name !== 'AbortError') {
          setState((prev) => ({ ...prev, error, loading: false }));
        }
      } finally {
        inFlight = false;
      }
    };

    const schedule = () => {
      timer = setInterval(() => {
        if (!document.hidden) run();
      }, intervalMs);
    };

    const onVisibility = () => {
      if (!document.hidden) run();
    };

    refreshRef.current = run;
    run();
    schedule();
    document.addEventListener('visibilitychange', onVisibility);

    return () => {
      cancelled = true;
      clearInterval(timer);
      controller?.abort();
      document.removeEventListener('visibilitychange', onVisibility);
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [intervalMs, ...deps]);

  const refresh = useCallback(() => refreshRef.current(), []);
  return { ...state, refresh };
}
