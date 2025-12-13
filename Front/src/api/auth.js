import request from './request';


const useMock = false;


export const loginApi = (data) => {
  if (useMock) {
    // 返回一个与后端接口相同 shape 的 Promise，模拟异步请求
    return new Promise((resolve) => {
      setTimeout(() => {
        let res;
        // 统一密码为 123456，方便测试
        if (data.user_name === 'admin' && (data.password === 'admin123' || data.password === '123456')) {
          // 管理员
          res = { code: 200, message: '登录成功', data: { user_name: 'admin', role: 1 } };
        } else if (data.user_name === 'input_user' && (data.password === 'input123' || data.password === '123456')) {
          // 数据输入人员
          res = { code: 200, message: '登录成功', data: { user_name: 'input_user', role: 2 } };
        } else if (data.user_name === 'business_user' && (data.password === 'business123' || data.password === '123456')) {
          // 业务人员
          res = { code: 200, message: '登录成功', data: { user_name: 'business_user', role: 3 } };
        } else if (data.user_name === 'quality_user' && (data.password === 'quality123' || data.password === '123456')) {
          // 质量人员
          res = { code: 200, message: '登录成功', data: { user_name: 'quality_user', role: 4 } };
        } else if (data.user_name === 'device_user' && (data.password === 'device123' || data.password === '123456')) {
          // 设备人员
          res = { code: 200, message: '登录成功', data: { user_name: 'device_user', role: 5 } };
        } else if (data.user_name === 'lab_user' && (data.password === 'lab123' || data.password === '123456')) {
          // 实验室人员
          res = { code: 200, message: '登录成功', data: { user_name: 'lab_user', role: 6 } };
        } else if (data.user_name !== 'admin' && data.user_name !== 'input_user' && data.user_name !== 'business_user' && data.user_name !== 'quality_user' && data.user_name !== 'device_user' && data.user_name !== 'lab_user') {
          res = { code: 401, message: '用户名不存在' };
        } else {
          res = { code: 401, message: '密码错误' };
        }
        resolve(res);
      }, 500); // 模拟网络延迟 500ms
    });
  }

  // 生产或未启用 mock 时，使用真实请求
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
// ... 其他代码保持不变 ...

// 修改自身密码：POST /api/user/update-password
// body参数：{ user_id: string, old_password: string, new_password: string }
export const updatePasswordApi = (payload) => {
  return request({
    url: '/api/user/update-password', // 匹配后端接口路径
    method: 'POST',
    // 后端使用@RequestParam接收，需要用params传递（而非data）
    params: {
      user_id: payload.userId,       // 对应后端user_id参数
      old_password: payload.oldPassword, // 对应后端old_password参数
      new_password: payload.newPassword  // 对应后端new_password参数
    }
  }).then(res => {
    if (res && typeof res === 'object' && 'code' in res) return res;
    return { code: 200, message: res?.message || '密码修改成功', data: res?.data ?? null };
  }).catch(err => {
    if (err && err.response) {
      return { code: err.response.status || 500, message: err.response.data?.message || '请求失败', data: null };
    }
    if (err && typeof err === 'object' && 'message' in err) {
      return { code: err.code || 500, message: err.message || '请求失败', data: null };
    }
    return Promise.reject(err);
  });
};