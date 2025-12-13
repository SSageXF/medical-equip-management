import request from '@/utils/request';

// const useMock = import.meta.env.VITE_MOCK === 'true' || import.meta.env.MODE === 'development';

const useMock = false;


/**
 * 获取标准详情
 * 接口: GET /standard/detail?standard_no=xxx
 * 返回示例 shape: { code:200, message:'查看成功', data: { standard_no, appendix_count, details: [ { appendix_id, appendix_data }, ... ] } }
 */
let mockStandards = JSON.parse(localStorage.getItem('mockStandards')) || [
  { id: 101, standard_no: 'GB 15811-2016', standard_name: '医疗器械安全标准', input_time: '2016-07-01', status: '已发布', appendices: [ { appendix_id: 0, appendix_data: '附录 A：范围与适用' }, { appendix_id:1, appendix_data: '附录 B：检验方法示例' } ] },
  { id: 102, standard_no: 'GB 15812-2018', standard_name: '产品性能要求', input_time: '2018-03-12', status: '已发布', appendices: [] },
  { id: 103, standard_no: 'TEST-001', standard_name: '示例标准条目', input_time: '2022-01-20', status: '待审核', appendices: [ { appendix_id:0, appendix_data: '示例附录' } ] }
];

// 计算当前最大ID（避免新增时ID重复）
let nextId = mockStandards.length > 0 
  ? Math.max(...mockStandards.map(item => item.id)) + 1 
  : 101;

// 同步数据到localStorage的工具函数
const syncToLocalStorage = () => {
  try {
    localStorage.setItem('mockStandards', JSON.stringify(mockStandards));
  } catch (e) {
    // ignore storage errors in environments without localStorage
  }
};
/**
 * 获取标准详情
 * 接口: GET /standard/detail?standard_no=xxx
 */
export const getStandardDetail = (standard_no) => {
  if (useMock) {
    return new Promise((resolve) => {
      setTimeout(() => {
        // 查找模拟数据库中是否存在
        const standard = mockStandards.find(item => item.standard_no === standard_no);
        if (!standard) {
          resolve({ code: 404, message: '该标准信息不存在，请确认操作', data: null });
          return;
        }

        // 如果该标准在 mockStandards 中存在并包含 appendices，则返回存储的附录
        const details = Array.isArray(standard.appendices) ? standard.appendices : [];

        resolve({
          code: 200,
          message: '查看成功',
          data: {
            standard_no,
            appendix_count: details.length,
            details
          }
        });
      }, 400);
    });
  }

  return request.get('/standard/detail', { params: { standard_no } }).then(res => {
    if (res && typeof res === 'object' && 'code' in res) return res;
    // normalize to {code,message,data}
    return { code: 200, message: res?.message || '', data: res?.data ?? res };
  }).catch(err => {
    if (err && err.response) return { code: err.response.status || 500, message: err.response.data?.message || '请求失败', data: null };
    return Promise.reject(err);
  });
};

/**
 * 搜索标准（mock）
 */
export const searchStandards = (keyword) => {
  if (useMock) {
    return new Promise((resolve) => {
      setTimeout(() => {
        const kw = keyword?.trim() || '';
        
        // 空关键字返回所有模拟数据
        if (kw === '') {
          resolve({ 
            code: 200, 
            message: '检索成功', 
            data: mockStandards 
          });
          return;
        }

        // 格式校验
        const hasYear = /\d{4}/.test(kw);
        if (!hasYear && !/^[A-Za-z0-9\-\s]+$/.test(kw)) {
          resolve({ code: 400, message: '请输入正确格式的标准编号（如 GB 15810-2019）', data: null });
          return;
        }

        // 搜索逻辑：匹配标准编号或名称
        const results = mockStandards.filter(item => 
          item.standard_no.includes(kw) || item.standard_name.includes(kw)
        );

        if (results.length > 0) {
          resolve({ 
            code: 200, 
            message: '检索成功', 
            data: results.length === 1 ? results[0] : results 
          });
        } else {
          resolve({ code: 404, message: '未查到该标准，请检查编号格式或年代号', data: null });
        }
      }, 300);
    });
  }

  return request.get('/standard/search', { params: { standard_no: keyword } }).then(res => {
    if (res && typeof res === 'object' && 'code' in res) return res;
    return { code: 200, message: res?.message || '', data: res?.data ?? res };
  }).catch(err => {
    if (err && err.response) return { code: err.response.status || 500, message: err.response.data?.message || '请求失败', data: null };
    return Promise.reject(err);
  });
};

/**
 * 新增标准
 */
export const addStandard = (payload) => {
  if (useMock) {
    return new Promise((resolve) => {
      setTimeout(() => {
        if (!payload || !payload.standard_no) {
          resolve({ code: 400, message: 'standard_no 为必填字段', data: null });
          return;
        }

        // 检查是否已存在相同编号
        const exists = mockStandards.some(item => item.standard_no === payload.standard_no);
        if (exists) {
          resolve({ code: 400, message: '该标准编号已存在', data: null });
          return;
        }

        // 添加到模拟数据库，保存 appendices（若有）并持久化
        const newStandard = {
          id: nextId++,
          standard_no: payload.standard_no,
          standard_name: payload.standard_name || '未命名标准',
          input_time: new Date().toISOString().split('T')[0], // 当前日期
          status: '待审核',
          appendices: Array.isArray(payload.appendices) ? payload.appendices.map(a => ({ appendix_id: Number(a.appendix_id), appendix_data: a.appendix_data })) : []
        };
        mockStandards.push(newStandard);
        syncToLocalStorage();

        resolve({ 
          code: 200, 
          message: '标准新增成功', 
          data: { standard_no: payload.standard_no } 
        });
      }, 400);
    });
  }

  return request.post('/api/addStandard', payload).then(res => {
    if (res && typeof res === 'object' && 'code' in res) return res;
    return { code: 200, message: res?.message || '标准新增成功', data: res?.data ?? res };
  }).catch(err => {
    if (err && err.response) return { code: err.response.status || 500, message: err.response.data?.message || '请求失败', data: null };
    return Promise.reject(err);
  });
};


/**
 * 修改标准
 * 接口: POST /api/changeStandard
 * 请求 body 示例: { standard_no: string, appendices: [ ... ] }
 */
export const changeStandard = (payload) => {
  if (useMock) {
    return new Promise((resolve) => {
      setTimeout(() => {
        if (!payload || !payload.standard_no) {
          resolve({ code: 400, message: 'standard_no 为必填字段', data: null });
          return;
        }
        // 在 mockStandards 中查找并更新对应标准的 appendices / name
        const idx = mockStandards.findIndex(s => s.standard_no === payload.standard_no);
        if (idx === -1) {
          resolve({ code: 404, message: '未找到该标准', data: null });
          return;
        }

        if (payload.standard_name) mockStandards[idx].standard_name = payload.standard_name;
        if (Array.isArray(payload.appendices)) {
          mockStandards[idx].appendices = payload.appendices.map(a => ({ appendix_id: Number(a.appendix_id), appendix_data: a.appendix_data }));
        }
        syncToLocalStorage();

        resolve({ code: 200, message: '修改成功', data: null });
      }, 300);
    });
  }

  return request.post('/api/changeStandard', payload).then(res => {
    if (res && typeof res === 'object' && 'code' in res) return res;
    return { code: 200, message: res?.message || '修改成功', data: res?.data ?? null };
  }).catch(err => {
    if (err && err.response) return { code: err.response.status || 500, message: err.response.data?.message || '请求失败', data: null };
    return Promise.reject(err);
  });
};

/**
 * 获取报错信息列表
 * 接口: POST /get_error_messages/get_error_messages
 */
export const getErrorMessages = () => {
  if (useMock) {
    return new Promise((resolve) => {
      setTimeout(() => {
        const messages = [
          { id: 1, standard_no: 'GB 15811-2016', error_desc: '附件解析失败', error_status: '未处理' },
          { id: 2, standard_no: 'TEST-001', error_desc: '缺少附录内容', error_status: '已处理' }
        ];
        resolve({ code: 200, message: '获取报错信息成功', data: messages });
      }, 300);
    });
  }

    // 后端文档中该接口可能返回 { code, message, error_messages: [...] }
    // 但项目其他位置期望 data 字段。这里做一层兼容性封装，
    // 将后端的 error_messages 映射到 data，保证调用方一致性。
    return request.post('/get_error_messages/get_error_messages').then(res => {
      if (res && typeof res === 'object' && 'code' in res) {
        return { code: res.code, message: res.message, data: res.error_messages ?? res.data ?? [] };
      }
      return { code: 200, message: res?.message || '', data: res?.error_messages ?? res?.data ?? [] };
    }).catch(err => {
      if (err && err.response) return { code: err.response.status || 500, message: err.response.data?.message || '请求失败', data: [] };
      return Promise.reject(err);
    });
};

/**
 * 发送报错信息到后端
 * 接口: POST /send_error_message/send_error_message
 * 请求 body 示例: { standard_no: string, error_desc: string }
 */
export const sendErrorMessage = (payload) => {
  if (useMock) {
    return new Promise((resolve) => {
      setTimeout(() => {
        if (!payload || !payload.standard_no || !payload.error_desc) {
          resolve({ code: 400, message: '参数不完整', data: null });
          return;
        }
        resolve({ code: 200, message: '发送成功', data: null });
      }, 300);
    });
  }

    // 直接返回后端响应并规范化
    return request.post('/send_error_message/send_error_message', payload).then(res => {
      if (res && typeof res === 'object' && 'code' in res) return { code: res.code, message: res.message, data: res.data ?? null };
      return { code: 200, message: res?.message || '发送成功', data: res?.data ?? null };
    }).catch(err => {
      if (err && err.response) return { code: err.response.status || 500, message: err.response.data?.message || '请求失败', data: null };
      return Promise.reject(err);
    });
};

/**
 * 删除文件
 * 接口: DELETE /error/deletefile/{fileId}
 */
export const deleteFile = (fileId) => {
  if (useMock) {
    return new Promise((resolve) => {
      setTimeout(() => {
        resolve({ code: 200, message: '删除成功' });
      }, 300);
    });
  }
  return request({
    url: `/error/deletefile/${fileId}`,
    method: 'delete'
  }).then(res => {
    if (res && typeof res === 'object') {
      if ('code' in res) return res;
      if ('success' in res) {
        return { code: res.success ? 200 : 400, message: res.message || (res.success ? '删除成功' : '删除失败'), data: res.data ?? res };
      }
    }
    return { code: 200, message: res?.message || '删除成功', data: res?.data ?? res };
  });
};

/**
 * 导出 Excel 文件流
 * 接口: GET /api/excel/export/{fileId}
 */
export const exportExcel = (fileId) => {
  if (useMock) {
    // 模拟返回 Blob 流
    return fetch('/sample.xlsx').then(res => {
      if (!res.ok) {
        throw new Error('Mock file not found');
      }
      return res.blob();
    });
  }
  return request({
    url: `/api/excel/export/${fileId}`,
    method: 'get',
    responseType: 'blob' // 重要：指定响应类型为 blob
  });
};

/**
 * 上传 Excel 文件
 * 接口: POST /api/excel/upload
 * 参数: formData
 */
export const uploadExcel = (formData) => {
  if (useMock) {
    return new Promise((resolve) => {
      setTimeout(() => {
        resolve({ code: 200, message: '上传成功' });
      }, 500);
    });
  }
  return request({
    url: '/api/excel/upload',
    method: 'post',
    data: formData,
    headers: { 'Content-Type': 'multipart/form-data' }
  }).then(res => {
    if (res && typeof res === 'object') {
      if ('code' in res) return res;
      if ('success' in res) {
        return { code: res.success ? 200 : 400, message: res.message || (res.success ? '上传成功' : '上传失败'), data: res.data ?? res };
      }
    }
    return { code: 200, message: res?.message || '上传成功', data: res?.data ?? res };
  });
};

/**
 * 删除标准
 * 接口: POST /api/deleteStandard
 */
export const deleteStandard = (payload) => {
  if (useMock) {
    return new Promise((resolve) => {
      setTimeout(() => {
        if (!payload || !payload.standard_no) {
          resolve({ code: 400, message: 'standard_no 为必填字段', data: null });
          return;
        }
        const idx = mockStandards.findIndex(s => s.standard_no === payload.standard_no);
        if (idx !== -1) {
          mockStandards.splice(idx, 1);
          syncToLocalStorage();
          resolve({ code: 200, message: '删除成功', data: null });
        } else {
          resolve({ code: 404, message: '未找到该标准', data: null });
        }
      }, 300);
    });
  }

  return request.post('/api/deleteStandard', payload).then(res => {
    if (res && typeof res === 'object' && 'code' in res) return res;
    return { code: 200, message: res?.message || '删除成功', data: res?.data ?? null };
  }).catch(err => {
    if (err && err.response) return { code: err.response.status || 500, message: err.response.data?.message || '请求失败', data: null };
    return Promise.reject(err);
  });
};

