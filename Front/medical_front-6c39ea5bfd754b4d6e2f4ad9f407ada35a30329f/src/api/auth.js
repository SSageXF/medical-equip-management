// src/api/auth.js
import request from './request';
export const loginApi = (data) => {
  return request({
    url: '/auth/login',
    method: 'POST',
    data
  }).then(res => {
    // res 已经是 response.data（由 utils/request 的拦截器处理）
    if (res && typeof res === 'object' && 'code' in res) return res;
    return { code: 200, message: res?.message || '登录成功', data: res?.data ?? res };
  }).catch(err => {
    if (err && err.response) {
      return { code: err.response.status || 500, message: err.response.data?.message || '请求失败', data: null };
    }
    return Promise.reject(err);
  });
};

// 修改自身密码：POST /user/password
// body: { Old_password: string, New_password: string }
export const updatePasswordApi = (payload) => {
  // 后端使用 @RequestParam，需要使用 params 或 application/x-www-form-urlencoded
  const params = new URLSearchParams();
  params.append('user_id', String(payload.user_id || ''));
  params.append('old_password', String(payload.old_password || ''));
  params.append('new_password', String(payload.new_password || ''));
  
  return request({
    url: '/user/password',
    method: 'POST',
    data: params,
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded'
    }
  }).then(res => {
    if (res && typeof res === 'object' && 'code' in res) return res;
    return { code: 200, message: res?.message || '密码修改成功', data: res?.data ?? null };
  }).catch(err => {
    // axios error
    if (err && err.response) {
      return { code: err.response.status || 500, message: err.response.data?.message || '请求失败', data: null };
    }
    // non-axios error
    if (err && typeof err === 'object' && 'message' in err) {
      return { code: err.code || 500, message: err.message || '请求失败', data: null };
    }
    return Promise.reject(err);
  });
};
