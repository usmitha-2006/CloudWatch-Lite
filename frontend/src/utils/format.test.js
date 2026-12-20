import { describe, expect, it } from 'vitest';
import { formatBytes, formatPercent, formatUptime, statusTone, timeAgo } from './format.js';

describe('formatBytes', () => {
  it('uses 1024-based units', () => {
    expect(formatBytes(0)).toBe('0 B');
    expect(formatBytes(1024)).toBe('1.00 KB');
    expect(formatBytes(16 * 1024 ** 3)).toBe('16.0 GB');
    expect(formatBytes(476 * 1024 ** 3)).toBe('476 GB');
  });
  it('handles bad input', () => {
    expect(formatBytes(-1)).toBe('–');
    expect(formatBytes(NaN)).toBe('–');
  });
});

describe('formatUptime', () => {
  it('shows the two most useful units', () => {
    expect(formatUptime(42)).toBe('42s');
    expect(formatUptime(125)).toBe('2m 5s');
    expect(formatUptime(3 * 3600 + 7 * 60)).toBe('3h 7m');
    expect(formatUptime(93784)).toBe('1d 2h 3m');
  });
  it('handles bad input', () => {
    expect(formatUptime(undefined)).toBe('–');
  });
});

describe('formatPercent / timeAgo / statusTone', () => {
  it('formats percentages', () => {
    expect(formatPercent(42.456)).toBe('42.5%');
    expect(formatPercent(NaN)).toBe('–');
  });
  it('describes elapsed time', () => {
    const now = Date.parse('2026-12-19T12:00:00Z');
    expect(timeAgo(now - 2000, now)).toBe('just now');
    expect(timeAgo(now - 30000, now)).toBe('30s ago');
    expect(timeAgo(now - 5 * 60000, now)).toBe('5 min ago');
    expect(timeAgo('2026-12-19T09:00:00Z', now)).toBe('3 h ago');
  });
  it('maps levels to tones', () => {
    expect(statusTone('CRITICAL').tone).toBe('critical');
    expect(statusTone('WARNING').tone).toBe('warning');
    expect(statusTone('OK').tone).toBe('ok');
  });
});
