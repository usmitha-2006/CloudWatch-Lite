import { act, renderHook } from '@testing-library/react';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { usePolling } from './usePolling.js';

beforeEach(() => vi.useFakeTimers());
afterEach(() => vi.useRealTimers());

describe('usePolling', () => {
  it('fetches immediately and then on every interval', async () => {
    const fetcher = vi.fn().mockResolvedValue({ cpu: 1 });
    const { result } = renderHook(() => usePolling(fetcher, 3000));

    await act(async () => { await vi.advanceTimersByTimeAsync(0); });
    expect(fetcher).toHaveBeenCalledTimes(1);
    expect(result.current.data).toEqual({ cpu: 1 });

    await act(async () => { await vi.advanceTimersByTimeAsync(3000); });
    expect(fetcher).toHaveBeenCalledTimes(2);
    await act(async () => { await vi.advanceTimersByTimeAsync(3000); });
    expect(fetcher).toHaveBeenCalledTimes(3);
  });

  it('keeps the last good data when a refresh fails', async () => {
    const fetcher = vi.fn()
      .mockResolvedValueOnce({ cpu: 5 })
      .mockRejectedValueOnce(new Error('boom'));
    const { result } = renderHook(() => usePolling(fetcher, 3000));

    await act(async () => { await vi.advanceTimersByTimeAsync(0); });
    await act(async () => { await vi.advanceTimersByTimeAsync(3000); });

    expect(result.current.data).toEqual({ cpu: 5 });
    expect(result.current.error.message).toBe('boom');
  });

  it('does not start a second request while one is still running', async () => {
    let release;
    const fetcher = vi.fn(() => new Promise((resolve) => { release = resolve; }));
    renderHook(() => usePolling(fetcher, 1000));

    await act(async () => { await vi.advanceTimersByTimeAsync(5000); });
    expect(fetcher).toHaveBeenCalledTimes(1);
    await act(async () => { release({}); await vi.advanceTimersByTimeAsync(0); });
  });

  it('stops polling after unmount', async () => {
    const fetcher = vi.fn().mockResolvedValue({});
    const { unmount } = renderHook(() => usePolling(fetcher, 1000));
    await act(async () => { await vi.advanceTimersByTimeAsync(0); });
    unmount();
    await act(async () => { await vi.advanceTimersByTimeAsync(5000); });
    expect(fetcher).toHaveBeenCalledTimes(1);
  });
});
