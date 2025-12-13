import request from '@/utils/request';

// const useMock = import.meta.env.VITE_MOCK === 'true' || import.meta.env.MODE === 'development';

const useMock = false;


// In-memory mock database for users
// role: 1=管理员,2=数据输入人员,3=业务人员,4=质量人员,5=设备人员,6=实验室人员
let mockUsers = [
  { user_id: 'u1', user_name: 'admin', role: 1, password: 'admin123' },
  { user_id: 'u2', user_name: 'input_user', role: 2, password: 'input123' },
  { user_id: 'u3', user_name: 'business_user', role: 3, password: 'biz123' },
  { user_id: 'u4', user_name: 'quality_user', role: 4, password: 'qa123' }
];

const genId = () => 'u' + Math.random().toString(36).slice(2, 9);

/**
 * 查询所有账号
 * GET /checkCount
 */
export const checkCount = () => {
  if (useMock) {
    return new Promise((resolve) => {
      setTimeout(() => {
        resolve({ code: 200, message: '查询成功', counts: mockUsers.slice() });
      }, 200);
    });
  }
  return request.get('/checkCount/checkCount').then(res => {
    if (res && typeof res === 'object' && ('code' in res || 'counts' in res)) return res.code ? res : { code: 200, message: res.message || '', data: res.counts ?? res };
    return { code: 200, message: '', data: res };
  }).catch(err => {
    if (err && err.response) return { code: err.response.status || 500, message: err.response.data?.message || '请求失败', data: null };
    return Promise.reject(err);
  });
};

export const getRoles = () => {
  const roles = [
    { value: 1, label: '管理员' },
    { value: 2, label: '数据输入人员' },
    { value: 3, label: '业务人员' },
    { value: 4, label: '质量人员' },
    { value: 5, label: '设备人员' },
    { value: 6, label: '实验室人员' }
  ];
  if (useMock) {
    return Promise.resolve({ code: 200, message: '成功', data: roles });
  }
  // No real backend endpoint provided; return resolved promise for now
  return Promise.resolve({ code: 200, message: '成功', data: roles });
};

/**
 * 新增账号
 * POST /addCount
 * body: { user_name, password, role }
 */
export const addCount = (data) => {
  if (useMock) {
    return new Promise((resolve) => {
      setTimeout(() => {
        // simple validation
        if (!data.user_name || !data.password) {
          resolve({ code: 400, message: '用户名和密码为必填', data: null });
          return;
        }
        const exists = mockUsers.find(u => u.user_name === data.user_name);
        if (exists) {
          resolve({ code: 400, message: '用户名已存在', data: null });
          return;
        }
        const newUser = { user_id: genId(), user_name: data.user_name, role: data.role != null ? data.role : 1, password: data.password };
        mockUsers.push(newUser);
        resolve({ code: 200, message: '账号添加成功', data: newUser });
      }, 300);
    });
  }
  return request.post('/addCount/addCount', data).then(res => {
    if (res && typeof res === 'object' && 'code' in res) return res;
    return { code: 200, message: res?.message || '账号添加成功', data: res?.data ?? res };
  }).catch(err => {
    if (err && err.response) return { code: err.response.status || 500, message: err.response.data?.message || '请求失败', data: null };
    return Promise.reject(err);
  });
};

/**
 * 删除账号
 * POST /deleteCount
 * body: { user_id }
 */
export const deleteCount = (data) => {
  if (useMock) {
    return new Promise((resolve) => {
      setTimeout(() => {
        const idx = mockUsers.findIndex(u => u.user_id === data.user_id);
        if (idx === -1) {
          resolve({ code: 404, message: '用户不存在' });
          return;
        }
        mockUsers.splice(idx, 1);
        resolve({ code: 200, message: '账户删除成功' });
      }, 200);
    });
  }
  return request.post('/deleteCount/deleteCount', data).then(res => {
    if (res && typeof res === 'object' && 'code' in res) return res;
    return { code: 200, message: res?.message || '账户删除成功', data: res?.data ?? null };
  }).catch(err => {
    if (err && err.response) return { code: err.response.status || 500, message: err.response.data?.message || '请求失败', data: null };
    return Promise.reject(err);
  });
};

/**
 * 修改密码
 * POST /changePassword
 * body: { user_id, new_password }
 */
export const changePassword = (data) => {
  if (useMock) {
    return new Promise((resolve) => {
      setTimeout(() => {
        const user = mockUsers.find(u => u.user_id === data.user_id);
        if (!user) {
          resolve({ code: 404, message: '用户不存在' });
          return;
        }
        // Update mock stored password so view can display it
        user.password = data.new_password;
        resolve({ code: 200, message: '密码修改成功' });
      }, 200);
    });
  }
  return request.post('/changePassword/changePassword', data).then(res => {
    if (res && typeof res === 'object' && 'code' in res) return res;
    return { code: 200, message: res?.message || '密码修改成功', data: res?.data ?? null };
  }).catch(err => {
    if (err && err.response) return { code: err.response.status || 500, message: err.response.data?.message || '请求失败', data: null };
    return Promise.reject(err);
  });
};
