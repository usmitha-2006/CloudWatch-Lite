import { render, screen, within } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { afterEach, describe, expect, it, vi } from 'vitest';
import App from '../App.jsx';

const current = {
  capturedAt: '2026-12-19T12:00:00Z',
  cpu: { usagePercent: 93.2, logicalCores: 8, physicalCores: 4, model: 'Test CPU', status: 'CRITICAL', warningThreshold: 70, criticalThreshold: 90 },
  memory: { usagePercent: 41.0, usedBytes: 6 * 1024 ** 3, totalBytes: 16 * 1024 ** 3, status: 'OK', warningThreshold: 75, criticalThreshold: 90 },
  disk: { usagePercent: 55.5, usedBytes: 100 * 1024 ** 3, totalBytes: 200 * 1024 ** 3, mount: '/', status: 'OK', warningThreshold: 80, criticalThreshold: 95 },
  uptimeSeconds: 93784,
  system: { hostname: 'test-host', osName: 'Linux', osVersion: '6.1' },
  health: { status: 'CRITICAL', reasons: ['CPU usage is 93.2% (critical limit 90%)'] },
};
const alerts = {
  activeCount: 1,
  alerts: [{ id: 1, metric: 'CPU', severity: 'CRITICAL', status: 'ACTIVE', message: 'CPU usage is 93.2% (critical threshold 90%)', metricValue: 93.2, thresholdValue: 90, triggeredAt: '2026-12-19T11:59:00Z', resolvedAt: null }],
};
const history = { from: '2026-12-19T11:45:00Z', to: '2026-12-19T12:00:00Z', minutes: 15, bucketSeconds: 3, points: [] };

function stubApi(overrides = {}) {
  globalThis.fetch = vi.fn(async (url) => {
   const table = {
  '/api/metrics/current': current,
  '/api/alerts': alerts,
  '/api/metrics/history': history,
  '/api/health': {
    status: 'UP',
    collector: 'UP',
    lastSampleAt: '2026-12-19T12:00:00Z',
  },
  ...overrides,
};
    const key = Object.keys(table).find((k) => String(url).startsWith(k));
    const value = table[key];
    if (value instanceof Error) throw value;
    return { ok: true, status: 200, text: async () => JSON.stringify(value) };
  });
}

afterEach(() => vi.restoreAllMocks());

describe('Overview dashboard', () => {
  it('renders live metrics, health, and alerts from the API', async () => {
    stubApi();
    render(<MemoryRouter><App /></MemoryRouter>);

    expect(await screen.findByLabelText('Server health')).toHaveTextContent('Critical');
    expect(screen.getByLabelText('Server health')).toHaveTextContent('CPU usage is 93.2%');
    expect(within(screen.getByLabelText('CPU utilization')).getByText('93.2')).toBeInTheDocument();
    expect(within(screen.getByLabelText('Memory utilization')).getByText('6.00 GB used of 16.0 GB')).toBeInTheDocument();
    expect(within(screen.getByLabelText('Disk utilization')).getByText(/on \//)).toBeInTheDocument();
    expect(within(screen.getByLabelText('Recent alerts')).getByText(/CPU usage is 93.2% \(critical threshold 90%\)/)).toBeInTheDocument();
    expect(screen.getByLabelText('1 active alerts')).toBeInTheDocument();
    expect(screen.getByText('Live', { exact: false })).toBeInTheDocument();
  });

  it('explains when the backend cannot be reached', async () => {
    stubApi({
      '/api/metrics/current': new TypeError('Failed to fetch'),
      '/api/alerts': new TypeError('Failed to fetch'),
      '/api/metrics/history': new TypeError('Failed to fetch'),
    });
    render(<MemoryRouter><App /></MemoryRouter>);
    expect(await screen.findByText('Cannot reach the backend')).toBeInTheDocument();
    expect(screen.getAllByText(/Is the backend running\?/).length).toBeGreaterThan(0);
  });
});
