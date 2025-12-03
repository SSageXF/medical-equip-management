import axios from 'axios';

// 1. 创建Axios实例，配置基础路径（替换为后端API基础路径，如http://localhost:8080）
const API_BASE = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';

const request = axios.create({
  baseURL: API_BASE, // 优先使用环境变量 VITE_API_BASE_URL，未设置时回退到 localhost
  timeout: 5000,
  headers: {
    'Content-Type': 'application/json'
  }
});

// 2. 请求拦截器：后续接口若需携带Token（如登录后），可在此添加（当前登录接口暂不需要）
request.interceptors.request.use(
  (config) => {
    // 示例：登录成功后，后续接口需携带Token时启用
    // const token = localStorage.getItem('token');
    // if (token) {
    //   config.headers.Authorization = `Bearer ${token}`;
    // }
    return config;
  },
  (error) => Promise.reject(error) // 拦截请求错误
);

// 3. 响应拦截器：统一处理后端返回的响应（如错误提示、状态码判断）
request.interceptors.response.use(
  (response) => {
    // 直接返回响应体中的data（简化后续组件中获取数据的代码）
    return response.data;
  },
  (error) => {
    // 统一捕获网络错误或后端500错误
    if (!error.response) {
      alert('网络异常，请检查后端服务是否启动');
    } else {
      // 后端返回500系统异常时提示
      if (error.response.status === 500) {
        alert('系统异常：' + (error.response.data?.message || '登录失败，请重试'));
      }
    }
    return Promise.reject(error);
  }
);

export default request;