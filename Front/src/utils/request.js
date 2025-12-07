// src/api/request.js
import axios from 'axios';

// 1. 创建Axios实例
const API_BASE = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';
const request = axios.create({
  baseURL: API_BASE, // 接口基础路径
  timeout: 5000,     // 默认超时时间
  headers: {
    'Content-Type': 'application/json'
  }
});

// 2. 请求拦截器：统一处理请求头（如Token）
request.interceptors.request.use(
  (config) => {
    // 登录后携带Token（按需启用）
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// 3. 响应拦截器：统一处理响应/错误
request.interceptors.response.use(
  (response) => {
    // 直接返回响应体的data，简化组件调用
    return response.data;
  },
  (error) => {
    // 统一错误提示
    if (!error.response) {
      alert('网络异常，请检查后端服务是否启动');
    } else {
      const { status, data } = error.response;
      if (status === 500) {
        alert(`系统异常：${data?.message || '操作失败，请重试'}`);
      } else if (status === 401) {
        alert('登录状态失效，请重新登录');
        // 可在此跳转登录页：router.push('/login')
      }
    }
    return Promise.reject(error);
  }
);

export default request;