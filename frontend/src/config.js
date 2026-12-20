/** Dashboard refresh interval for live metrics and alerts. */
export const REFRESH_MS = 3000;

/** History ranges offered in the UI. */
export const HISTORY_RANGES = [
  { label: '15 min', minutes: 15 },
  { label: '1 hour', minutes: 60 },
  { label: '6 hours', minutes: 360 },
  { label: '24 hours', minutes: 1440 },
];

/** Base URL of the REST API. Empty means "same origin" (the Vite dev proxy forwards /api). */
export const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL || '').replace(/\/$/, '');
