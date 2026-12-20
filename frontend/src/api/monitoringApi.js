import { request } from './client.js';

export const getCurrentMetrics = (signal) => request('/api/metrics/current', { signal });

export const getHistory = (minutes, signal) =>
  request(`/api/metrics/history?minutes=${encodeURIComponent(minutes)}`, { signal });

export const getAlerts = ({ status = 'all', limit = 20 } = {}, signal) =>
  request(`/api/alerts?status=${encodeURIComponent(status)}&limit=${encodeURIComponent(limit)}`, { signal });

export const getThresholds = (signal) => request('/api/thresholds', { signal });

export const updateThreshold = (metric, values) =>
  request(`/api/thresholds/${encodeURIComponent(metric)}`, { method: 'PUT', body: values });

export const getHealth = (signal) => request('/api/health', { signal });
