import { defineConfig, loadEnv } from 'vite';
import react from '@vitejs/plugin-react';
import tailwindcss from '@tailwindcss/vite';

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, import.meta.dirname, '');
  return {
    plugins: [react(), tailwindcss()],
    // Existing deployments already define REACT_APP_* variables, so keep reading them.
    envPrefix: ['VITE_', 'REACT_APP_'],
    server: {
      port: 3000,
      proxy: { '/api': { target: env.BACKEND_URL || 'http://localhost:8080', changeOrigin: true } },
    },
    build: { outDir: 'build' },
  };
});
