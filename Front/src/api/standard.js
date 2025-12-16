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

const normalizeErrorItem = (item) => {
  if (!item || typeof item !== 'object') return item
  const error_id = item.error_id ?? item.errorId ?? item.id
  const standard_no = item.standard_no ?? item.standardNo ?? item.stand_no ?? item.standNo
  const standard_name = item.standard_name ?? item.standardName
  const error_info = item.error_info ?? item.errorInfo ?? item.eorro_info ?? item.eorroInfo
  const error_desc = item.error_desc ?? item.errorDesc ?? item.desc ?? item.description
  
  // 确保状态字段统一处理：尝试多种可能的字段名，优先使用 error_status（数据库字段名）
  // 注意：数据库字段 error_status 是 tinyint，可能的值：null, 0, 1
  const rawStatus = item.error_status ?? item.errorStatus ?? item.status ?? item.error_state ?? item.errorState
  
  // 统一转换为数字：0=未处理，1=已处理
  // 处理各种可能的格式：数字1、字符串"1"、布尔值true、null等
  let error_status = 0
  if (rawStatus == null || rawStatus === undefined) {
    // 如果状态为 null 或 undefined，默认为未处理
    error_status = 0
  } else if (rawStatus === 1 || rawStatus === '1' || rawStatus === true || rawStatus === 'true') {
    error_status = 1
  } else if (rawStatus === 0 || rawStatus === '0' || rawStatus === false || rawStatus === 'false') {
    error_status = 0
  } else {
    // 尝试转换为数字
    const numStatus = Number(rawStatus)
    if (!isNaN(numStatus)) {
      error_status = numStatus === 1 ? 1 : 0
    } else {
      error_status = 0
    }
  }
  
  const status = error_status // 同时设置 status 字段，确保兼容性
  
  // 返回标准化后的对象，确保 error_status 和 status 字段被正确设置
  // 注意：将 error_status 和 status 放在最后，确保覆盖原始对象中的同名字段
  return { ...item, error_id, standard_no, standard_name, error_info, error_desc, error_status, status }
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
 * 接口(以 Vite 代理为准):
 * - GET /get_error_messages/get_error_messages
 * - 兼容旧：GET /error/get_error_messages
 */
export const getErrorMessages = () => {
  const pickList = (res) => {
    // 兼容多种返回：{code,message,error_messages:[]}/{code,message,data:[]}/{data:{...}}/纯数组
    const root = res && typeof res === 'object' ? res : {}
    const inner = root.data && typeof root.data === 'object' ? root.data : null
    const list =
      root.error_messages ??
      root.errorMessages ??
      root.messages ??
      root.list ??
      root.counts ??
      root.data ??
      inner?.error_messages ??
      inner?.errorMessages ??
      inner?.data ??
      inner?.list
    return Array.isArray(list) ? list : []
  }

  const normalizeRes = (res) => {
    if (Array.isArray(res)) return { code: 200, message: '', data: res.map(normalizeErrorItem) }
    if (res && typeof res === 'object' && 'code' in res) {
      return { code: res.code, message: res.message, data: pickList(res).map(normalizeErrorItem) }
    }
    return { code: 200, message: res?.message || '', data: pickList(res).map(normalizeErrorItem) }
  }

  // 以 ErrorController 为准：GET /error/get_error_messages
  return request.get('/error/get_error_messages').then((res) => normalizeRes(res)).catch((err) => {
    const handled = normalizeError(err)
    if (handled) return { ...handled, data: [] }
    return Promise.reject(err)
  })
}

/**
 * 新增报错信息到后端（ErrorController）
 * 接口: POST /error/add
 * 请求 body 示例: { standard_no: string, standard_name: string, error_info: string }
 */
export const sendErrorMessage = (payload) => {
  const body = {
    standard_no: payload?.standard_no ?? payload?.standardNo,
    standard_name: payload?.standard_name ?? payload?.standardName,
    // 兼容旧字段 error_desc，以及用户口误 eorro_info
    error_info: payload?.error_info ?? payload?.eorro_info ?? payload?.error_desc
  }

  return request.post('/error/add', body).then((res) => normalize(res, '发送成功')).catch((err) => {
    const handled = normalizeError(err)
    if (handled) return handled
    return Promise.reject(err)
  })
}

/**
 * 数据输入员/处理人：提交（将状态从 0 -> 1）
 * 接口: POST /error/submit/{errorId}
 */
export const submitError = (errorId) => {
  return request
    .post(`/error/submit/${errorId}`)
    .then((res) => normalize(res, '提交成功'))
    .catch((err) => {
      const handled = normalizeError(err)
      if (handled) return handled
      return Promise.reject(err)
    })
}

/**
 * 删除报错记录
 * 接口: DELETE /error/delete/{errorId}
 */
export const deleteError = (errorId) => {
  return request({ url: `/error/delete/${errorId}`, method: 'delete' })
    .then((res) => normalize(res, '删除成功'))
    .catch((err) => {
      const handled = normalizeError(err)
      if (handled) return handled
      return Promise.reject(err)
    })
}

// 数据输入员：反馈报错处理结果
// 后端：POST /feedback/dataFixComplete  (@RequestParam: error_id, error_status, standard_no[可选])
export const sendDataFixComplete = (payload) => {
  const params = new URLSearchParams()
  params.append('error_id', String(payload?.error_id ?? ''))
  params.append('error_status', String(payload?.error_status ?? ''))
  if (payload?.standard_no) params.append('standard_no', String(payload.standard_no))

  return request({
    url: '/feedback/dataFixComplete',
    method: 'POST',
    data: params,
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' }
  })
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
  return request({ url: `/error/delete_file/${fileId}`, method: 'delete' }).then((res) => {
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

