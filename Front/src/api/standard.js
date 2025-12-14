import request from '@/utils/request'

const normalize = (res, fallbackMessage = '') => {
  if (res && typeof res === 'object' && 'code' in res) return res
  return { code: 200, message: res?.message || fallbackMessage, data: res?.data ?? res }
}

const normalizeError = (err, fallbackMessage = '请求失败') => {
  if (err && err.response) {
    return {
      code: err.response.status || 500,
      message: err.response.data?.message || fallbackMessage,
      data: null
    }
  }
  return null
}

/**
 * 获取标准详情
 * 接口: GET /standard/detail?standard_no=xxx
 */
export const getStandardDetail = (standard_no) => {
  return request
    .get('/standard/detail', { params: { standard_no } })
    .then((res) => normalize(res))
    .catch((err) => {
      const handled = normalizeError(err)
      if (handled) return handled
      return Promise.reject(err)
    })
}

/**
 * 搜索标准（mock）
 */
export const searchStandards = (keyword) => {
  return request
    .get('/standard/search', { params: { standard_no: keyword } })
    .then((res) => normalize(res))
    .catch((err) => {
      const handled = normalizeError(err)
      if (handled) return handled
      return Promise.reject(err)
    })
}

/**
 * 新增标准
 */
export const addStandard = (payload) => {
  return request
    .post('/api/addStandard', payload)
    .then((res) => normalize(res, '标准新增成功'))
    .catch((err) => {
      const handled = normalizeError(err)
      if (handled) return handled
      return Promise.reject(err)
    })
}


/**
 * 修改标准
 * 接口: POST /api/changeStandard
 * 请求 body 示例: { standard_no: string, appendices: [ ... ] }
 */
export const changeStandard = (payload) => {
  return request
    .post('/api/changeStandard', payload)
    .then((res) => normalize(res, '修改成功'))
    .catch((err) => {
      const handled = normalizeError(err)
      if (handled) return handled
      return Promise.reject(err)
    })
}

/**
 * 获取报错信息列表
 * 接口: POST /get_error_messages/get_error_messages
 */
export const getErrorMessages = () => {
  // 兼容后端返回 { error_messages: [...] } 或 { data: [...] }
  return request
    .post('/get_error_messages/get_error_messages')
    .then((res) => {
      if (res && typeof res === 'object' && 'code' in res) {
        return { code: res.code, message: res.message, data: res.error_messages ?? res.data ?? [] }
      }
      return { code: 200, message: res?.message || '', data: res?.error_messages ?? res?.data ?? [] }
    })
    .catch((err) => {
      const handled = normalizeError(err)
      if (handled) return { ...handled, data: [] }
      return Promise.reject(err)
    })
}

/**
 * 发送报错信息到后端
 * 接口: POST /send_error_message/send_error_message
 * 请求 body 示例: { standard_no: string, error_desc: string }
 */
export const sendErrorMessage = (payload) => {
  return request
    .post('/send_error_message/send_error_message', payload)
    .then((res) => normalize(res, '发送成功'))
    .catch((err) => {
      const handled = normalizeError(err)
      if (handled) return handled
      return Promise.reject(err)
    })
}

/**
 * 删除文件
 * 接口: DELETE /error/deletefile/{fileId}
 */
export const deleteFile = (fileId) => {
  return request({ url: `/error/deletefile/${fileId}`, method: 'delete' }).then((res) => {
    if (res && typeof res === 'object') {
      if ('code' in res) return res
      if ('success' in res) {
        return {
          code: res.success ? 200 : 400,
          message: res.message || (res.success ? '删除成功' : '删除失败'),
          data: res.data ?? res
        }
      }
    }
    return normalize(res, '删除成功')
  })
}

/**
 * 导出 Excel 文件流
 * 接口: GET /api/excel/export/{fileId}
 */
export const exportExcel = (fileId) => {
  return request({
    url: `/api/excel/export/${fileId}`,
    method: 'get',
    responseType: 'blob', // 重要：指定响应类型为 blob
    timeout: 30000
  });
};

/**
 * 上传 Excel 文件
 * 接口: POST /api/excel/upload
 * 参数: formData
 */
export const uploadExcel = (formData) => {
  return request({
    url: '/api/excel/upload',
    method: 'post',
    data: formData,
    headers: { 'Content-Type': 'multipart/form-data' },
    timeout: 30000
  }).then(res => {
    if (res && typeof res === 'object') {
      if ('code' in res) return res;
      if ('success' in res) {
        return { code: res.success ? 200 : 400, message: res.message || (res.success ? '上传成功' : '上传失败'), data: res.data ?? res };
      }
    }
    return normalize(res, '上传成功')
  })
}

/**
 * 删除标准
 * 接口: POST /api/deleteStandard
 */
export const deleteStandard = (payload) => {
  return request
    .post('/api/deleteStandard', payload)
    .then((res) => normalize(res, '删除成功'))
    .catch((err) => {
      const handled = normalizeError(err)
      if (handled) return handled
      return Promise.reject(err)
    })
}

