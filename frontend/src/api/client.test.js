import { afterEach, describe, expect, it, vi } from 'vitest';
import { ApiError, request } from './client.js';

function mockFetch(response) {
  globalThis.fetch = vi.fn().mockResolvedValue(response);
}
const jsonResponse = (status, body) => ({
  ok: status >= 200 && status < 300,
  status,
  text: async () => (body === undefined ? '' : JSON.stringify(body)),
});

afterEach(() => vi.restoreAllMocks());

describe('request', () => {
  it('returns parsed JSON on success', async () => {
    mockFetch(jsonResponse(200, { ok: true }));
    await expect(request('/api/health')).resolves.toEqual({ ok: true });
  });

  it('sends JSON bodies with the right header', async () => {
    mockFetch(jsonResponse(200, {}));
    await request('/api/thresholds/CPU', { method: 'PUT', body: { warningPercent: 60 } });
    const [, options] = globalThis.fetch.mock.calls[0];
    expect(options.method).toBe('PUT');
    expect(options.headers['Content-Type']).toBe('application/json');
    expect(options.body).toBe('{"warningPercent":60}');
  });

  it('turns backend errors into ApiError with message, status and details', async () => {
    mockFetch(jsonResponse(400, { message: 'Validation failed', details: ['warningPercent: is required'] }));
    const error = await request('/api/x').catch((e) => e);
    expect(error).toBeInstanceOf(ApiError);
    expect(error.status).toBe(400);
    expect(error.message).toBe('Validation failed');
    expect(error.details).toEqual(['warningPercent: is required']);
  });

  it('falls back to a generic message when the error body is not JSON', async () => {
    mockFetch({ ok: false, status: 502, text: async () => '<html>Bad gateway</html>' });
    const error = await request('/api/x').catch((e) => e);
    expect(error.message).toBe('Request failed with status 502');
  });

  it('explains network failures in plain language', async () => {
    globalThis.fetch = vi.fn().mockRejectedValue(new TypeError('Failed to fetch'));
    const error = await request('/api/x').catch((e) => e);
    expect(error).toBeInstanceOf(ApiError);
    expect(error.message).toMatch(/Cannot reach the CloudWatch Lite API/);
  });
});
