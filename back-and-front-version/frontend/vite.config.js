import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    proxy: {
      '/api/admin/products': {
        target: 'http://localhost:8082',
        changeOrigin: true
      },
      '/api/products': {
        target: 'http://localhost:8082',
        changeOrigin: true
      },
      '/files': {
        target: 'http://localhost:8082',
        changeOrigin: true
      },
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})