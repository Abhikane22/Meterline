import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
import tailwindcss from '@tailwindcss/vite';
export default defineConfig({ plugins: [react(), tailwindcss()], server: { proxy: { '/api': 'http://localhost:8080' } }, build: { rollupOptions: { output: { manualChunks: { react: ['react', 'react-dom'], router: ['react-router-dom'], charts: ['recharts'], query: ['@tanstack/react-query'], icons: ['lucide-react'] } } } } });
