import { fileURLToPath, URL } from 'node:url'

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'

// https://vite.dev/config/
export default defineConfig({
  plugins: [
    vue(),
    vueDevTools(),
  ],
  // 新增：接口请求代理配置（解决跨域+转发请求到后端）
  // vite.config.js 中的 server.proxy 部分
  server: {
    proxy: {
      // 统一把前端发出的真实后端路径转发到后端服务，路径不做改写
      '/api': { target: 'http://localhost:8080', changeOrigin: true },
      '/error': { target: 'http://localhost:8080', changeOrigin: true },
      '/auth': { target: 'http://localhost:8080', changeOrigin: true },
      '/user': { target: 'http://localhost:8080', changeOrigin: true },
      '/standard': { target: 'http://localhost:8080', changeOrigin: true },
      '/excel': { target: 'http://localhost:8080', changeOrigin: true },
      // 新增：newfeature 路径代理配置
      '/newfeature': { target: 'http://localhost:8080', changeOrigin: true },
      // 管理员模块接口
      '/checkCount': { target: 'http://localhost:8080', changeOrigin: true },
      '/addCount': { target: 'http://localhost:8080', changeOrigin: true },
      '/deleteCount': { target: 'http://localhost:8080', changeOrigin: true },
      '/changePassword': { target: 'http://localhost:8080', changeOrigin: true },
      // 报错模块接口
      '/get_error_messages': { target: 'http://localhost:8080', changeOrigin: true },
      '/send_error_message': { target: 'http://localhost:8080', changeOrigin: true }
    }
  },
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    },
  },
})