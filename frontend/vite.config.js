import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  server: {
    host: '0.0.0.0',
    proxy: {
      '/api/movies': process.env.CATALOG_PROXY_TARGET || 'http://localhost:8081',
      '/api/shows': process.env.CINEMA_PROXY_TARGET || 'http://localhost:8082',
      '/api/inventory': process.env.INVENTORY_PROXY_TARGET || 'http://localhost:8083',
      '/api/bookings': process.env.BOOKING_PROXY_TARGET || 'http://localhost:8084',
    },
  },
});
