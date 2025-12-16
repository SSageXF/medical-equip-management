import request from '@/utils/request';

/**
 * 查询所有账号
 * GET /checkCount
 */
export const checkCount = () => {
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
  return Promise.resolve({ code: 200, message: '成功', data: roles });
};

/**
 * 新增账号
 * POST /addCount
 * body: { user_name, password, role }
 */
export const addCount = (data) => {
  // 后端为 @RequestParam，需用表单/查询参数方式提交
  const params = new URLSearchParams();
  params.append('user_id', data?.user_id ?? '');
  params.append('user_name', data?.user_name ?? '');
  params.append('password', data?.password ?? '');
  params.append('role', data?.role ?? '');
  return request.post('/addCount/addCount', params, {
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' }
  }).then(res => {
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
  // 后端 DeleteCountController 为 GET + @RequestParam
  return request.get('/deleteCount/deleteCount', { params: { user_id: data?.user_id } }).then(res => {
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
  // 后端为 @RequestParam：GET /changePassword/changePassword?user_id=...&new_password=...
  return request.get('/changePassword/changePassword', { params: data }).then(res => {
    if (res && typeof res === 'object' && 'code' in res) return res;
    return { code: 200, message: res?.message || '密码修改成功', data: res?.data ?? null };
  }).catch(err => {
    if (err && err.response) return { code: err.response.status || 500, message: err.response.data?.message || '请求失败', data: null };
    return Promise.reject(err);
  });
};
