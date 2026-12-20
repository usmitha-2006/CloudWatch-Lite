import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// During development the browser talks to Vite, which forwards /api to the Spring Boot backend.
// That avoids CORS entirely. Override the target with VITE_PROXY_TARGET if the backend runs elsewhere.
const backend = process.env.VITE_PROXY_TARGET || 'http://localhost:8080';

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': { target: backend, changeOrigin: true },
    },
  },
  test: {
    environment: 'jsdom',
    globals: true,
    setupFiles: './src/test/setup.js',
    css: false,
  },
});
