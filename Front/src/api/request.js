// src/api/request.js
import axios from 'axios'

// 统一 axios 实例：不包含 mock，仅走真实后端。
// baseURL 置空，保留调用方传入的真实路径（由 Vite proxy 转发到后端）。
const service = axios.create({
  baseURL: '',
  timeout: 5000,
  headers: { 'Content-Type': 'application/json' }
})

// 请求拦截器（可选：后续加Token用）
service.interceptors.request.use(
  (config) => {
    // 登录后可添加Token：
    // const token = localStorage.getItem('token')
    // if (token) config.headers.Authorization = `Bearer ${token}`
    return config
  },
  (error) => {
    console.error('请求发送失败：', error)
    alert(`请求失败：${error.message}`)
    return Promise.reject(error)
  }
)

// 响应拦截器（完全匹配你的接口设计）
service.interceptors.response.use(
  (response) => {
    // 文件流下载（blob/arraybuffer）直接返回二进制
    const rt = response?.config?.responseType
    if (rt === 'blob' || rt === 'arraybuffer') return response.data

    // 统一返回后端 body：由页面/业务代码按 res.code 处理
    return response.data
  },
  (error) => {
    let errorMsg = '接口调用失败'
    if (error.response) {
      // 同样增加兜底值
      errorMsg = error.response.data.message || `HTTP错误：${error.response.status}`
    } else {
      errorMsg = error.message
    }
    alert(`调用失败：${errorMsg}`)
    console.error('错误详情：', error)
    return Promise.reject(error)
  }
)

// 默认导出（确保user.js能导入）
export default service