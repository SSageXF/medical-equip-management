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
    '/api': {
      target: 'http://localhost:8080', // 你的后端服务地址
      changeOrigin: true,
      // 新增：删除请求路径中的/api前缀，与后端路径匹配
      rewrite: (path) => path.replace(/^\/api/, '')
    }
  }
},
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    },
  },
})