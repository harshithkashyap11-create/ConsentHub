import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react()],
  build: { rollupOptions: { input: { app: "index.html", docs: "api-docs.html" } } },
  server: {
    proxy: {
      '/api/v1/univault': { target: process.env.UNIVAULT_PROXY_TARGET ?? 'http://localhost:8082', changeOrigin: true },
      '/api/v1/talentportal': { target: process.env.TALENTPORTAL_PROXY_TARGET ?? 'http://localhost:8083', changeOrigin: true },
      '/api/': { target: process.env.API_PROXY_TARGET ?? 'http://localhost:8080', changeOrigin: true },
      '/actuator': { target: process.env.API_PROXY_TARGET ?? 'http://localhost:8080', changeOrigin: true },
    },
  },
})
