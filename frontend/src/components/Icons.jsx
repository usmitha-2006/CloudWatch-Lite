const base = { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 1.8, strokeLinecap: 'round', strokeLinejoin: 'round', 'aria-hidden': true };

export const OverviewIcon = () => (
  <svg {...base}><rect x="3" y="3" width="7" height="9" rx="1" /><rect x="14" y="3" width="7" height="5" rx="1" /><rect x="14" y="12" width="7" height="9" rx="1" /><rect x="3" y="16" width="7" height="5" rx="1" /></svg>
);
export const MetricsIcon = () => (
  <svg {...base}><path d="M3 3v18h18" /><path d="m7 15 4-5 3 3 5-7" /></svg>
);
export const AlertsIcon = () => (
  <svg {...base}><path d="M6 8a6 6 0 1 1 12 0c0 7 3 8 3 8H3s3-1 3-8" /><path d="M10.3 20a1.9 1.9 0 0 0 3.4 0" /></svg>
);
export const SettingsIcon = () => (
  <svg {...base}><path d="M4 6h10M18 6h2M4 12h4M12 12h8M4 18h12M20 18h0" /><circle cx="16" cy="6" r="2" /><circle cx="10" cy="12" r="2" /><circle cx="18" cy="18" r="2" /></svg>
);
export const LogoMark = () => (
  <svg width="28" height="28" viewBox="0 0 32 32" aria-hidden="true"><rect width="32" height="32" rx="7" fill="#111a2e" stroke="#1f2d49" /><path d="M4 18h6l3-8 5 14 3-9 2 3h5" fill="none" stroke="#2fd08a" strokeWidth="2.4" strokeLinecap="round" strokeLinejoin="round" /></svg>
);
