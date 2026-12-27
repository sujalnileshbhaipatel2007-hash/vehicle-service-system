import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// strictPort: the backend's CORS rule names 5173, so fail loudly instead of moving to another port
export default defineConfig({ plugins: [react()], server: { port: 5173, strictPort: true } });
