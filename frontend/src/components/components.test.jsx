import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { afterEach, describe, expect, it, vi } from 'vitest';
import AlertList from './AlertList.jsx';
import MetricCard from './MetricCard.jsx';
import ThresholdEditor, { validateThresholds } from './ThresholdEditor.jsx';
import ThresholdMeter from './ThresholdMeter.jsx';

afterEach(() => vi.restoreAllMocks());

describe('MetricCard / ThresholdMeter', () => {
  it('shows the reading, the status word and the detail line', () => {
    render(<MetricCard name="CPU" usagePercent={93.2} status="CRITICAL" warning={70} critical={90} detail="8 logical cores" />);
    expect(screen.getByText('93.2')).toBeInTheDocument();
    expect(screen.getByText('Critical')).toHaveClass('tone-critical');
    expect(screen.getByText('8 logical cores')).toBeInTheDocument();
  });

  it('exposes the meter to assistive technology and marks both limits', () => {
    render(<ThresholdMeter label="Memory" value={41.26} warning={75} critical={90} tone="ok" />);
    const meter = screen.getByRole('meter', { name: 'Memory usage' });
    expect(meter).toHaveAttribute('aria-valuenow', '41');
    expect(screen.getByText('75%')).toBeInTheDocument();
    expect(screen.getByText('90%')).toBeInTheDocument();
  });
});

describe('AlertList', () => {
  const alerts = [
    { id: 2, metric: 'CPU', severity: 'CRITICAL', status: 'ACTIVE', message: 'CPU usage is 95.0% (critical threshold 90%)', triggeredAt: new Date().toISOString(), resolvedAt: null },
    { id: 1, metric: 'DISK', severity: 'WARNING', status: 'RESOLVED', message: 'Disk usage is 81.0% (warning threshold 80%)', triggeredAt: '2026-12-19T10:00:00Z', resolvedAt: '2026-12-19T10:20:00Z' },
  ];

  it('lists alerts with their state', () => {
    render(<AlertList alerts={alerts} />);
    expect(screen.getByText(/CPU usage is 95.0%/)).toBeInTheDocument();
    expect(screen.getByText('Critical, active')).toBeInTheDocument();
    expect(screen.getByText('Resolved')).toBeInTheDocument();
    expect(screen.getByText(/lasted 20 min/)).toBeInTheDocument();
  });

  it('shows an explanation when there is nothing to show', () => {
    render(<AlertList alerts={[]} />);
    expect(screen.getByText(/No alerts yet/)).toBeInTheDocument();
  });
});

describe('validateThresholds', () => {
  it('accepts a valid pair', () => expect(validateThresholds(70, 90)).toBe(''));
  it('rejects warning >= critical', () => expect(validateThresholds(90, 90)).toMatch(/lower than/));
  it('rejects out-of-range and non-numeric values', () => {
    expect(validateThresholds(0, 50)).toMatch(/above 0/);
    expect(validateThresholds(50, 101)).toMatch(/at most 100/);
    expect(validateThresholds(NaN, 50)).toMatch(/numbers/);
  });
});

describe('ThresholdEditor', () => {
  const thresholds = [{ metric: 'CPU', warningPercent: 70, criticalPercent: 90, enabled: true, updatedAt: 't' }];

  function mockPut(response) {
    globalThis.fetch = vi.fn().mockResolvedValue({
      ok: response.status < 300,
      status: response.status,
      text: async () => JSON.stringify(response.body),
    });
  }

  it('saves changed limits through PUT /api/thresholds/CPU', async () => {
    mockPut({ status: 200, body: { metric: 'CPU', warningPercent: 60, criticalPercent: 85, enabled: true, updatedAt: 't2' } });
    const onSaved = vi.fn();
    const user = userEvent.setup();
    render(<ThresholdEditor thresholds={thresholds} onSaved={onSaved} />);

    const save = screen.getByRole('button', { name: 'Save' });
    expect(save).toBeDisabled(); // nothing changed yet

    await user.clear(screen.getByLabelText('Warning at (%)'));
    await user.type(screen.getByLabelText('Warning at (%)'), '60');
    await user.clear(screen.getByLabelText('Critical at (%)'));
    await user.type(screen.getByLabelText('Critical at (%)'), '85');
    await user.click(save);

    const [url, options] = globalThis.fetch.mock.calls[0];
    expect(url).toBe('/api/thresholds/CPU');
    expect(options.method).toBe('PUT');
    expect(JSON.parse(options.body)).toEqual({ warningPercent: 60, criticalPercent: 85, enabled: true });
    expect(onSaved).toHaveBeenCalledWith(expect.objectContaining({ warningPercent: 60 }));
    expect(await screen.findByText(/Saved/)).toBeInTheDocument();
  });

  it('blocks saving when warning is not below critical', async () => {
    const user = userEvent.setup();
    render(<ThresholdEditor thresholds={thresholds} onSaved={vi.fn()} />);
    await user.clear(screen.getByLabelText('Warning at (%)'));
    await user.type(screen.getByLabelText('Warning at (%)'), '95');
    expect(screen.getByRole('button', { name: 'Save' })).toBeDisabled();
    expect(screen.getByText(/warning limit must be lower/)).toBeInTheDocument();
  });

  it('shows the backend error message when saving fails', async () => {
    mockPut({ status: 400, body: { message: 'Validation failed', details: ['warningPercent: must be greater than 0'] } });
    const user = userEvent.setup();
    render(<ThresholdEditor thresholds={thresholds} onSaved={vi.fn()} />);
    await user.click(screen.getByLabelText('Alerts on'));
    await user.click(screen.getByRole('button', { name: 'Save' }));
    expect(await screen.findByText(/Validation failed/)).toBeInTheDocument();
  });
});
