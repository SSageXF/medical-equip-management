// src/api/report.js
import request from '@/api/request';

// ---------------- 原有接口（完全保留逻辑） ----------------
/**
 * 获取所有项目列表（按标准分组）
 * @param {string} fileId 可选：指定文件ID筛选
 */
export const getProjectList = (fileId) => {
  return request({
    // 后端 Excel 相关接口统一挂在 /api/excel 下（vite proxy 会转发）
    url: '/excel/project/list',
    method: 'get',
    params: fileId ? { fileId } : {} // 可选参数：fileId
  }).then(res => {
    // 后端可能直接返回数组，也可能返回 {code,data}
    if (Array.isArray(res)) return { code: 200, message: '获取成功', data: res };
    if (res && typeof res === 'object' && 'code' in res) return res;
    return { code: 200, message: res?.message || '获取成功', data: res?.data ?? res };
  });
};

/**
 * 导出选中的项目
 * @param {Array} selectedItems 包含fileId、projectNo、fieldName的选中项数组
 */
export const exportSelectedProjects = (selectedItems) => {
  return request({
    url: '/excel/export/selected',
    method: 'post',
    data: selectedItems, // 请求体为选中项数组
    responseType: 'blob' // 接收文件流（Excel）
  });
};

// ---------------- 补全缺失的Excel相关接口 ----------------
/**
 * 根据fileId导出单个Excel文件（用于预览）
 * @param {string} fileId 文件ID
 */
export const exportExcel = (fileId) => {
  return request({
    url: `/api/excel/export/${fileId}`,
    method: 'get',
    responseType: 'blob' // 关键：接收文件流
  });
};

/**
 * 删除指定fileId的Excel文件（保存前删除旧文件）
 * @param {string} fileId 文件ID
 */
export const deleteFile = (fileId) => {
  return request({
    // 对应：DELETE /error/deletefile/{fileId}
    url: `/error/delete_file/${fileId}`,
    method: 'delete'
  }).then(res => {
    if (res && typeof res === 'object') {
      if ('code' in res) return res
      if ('success' in res) {
        return { code: res.success ? 200 : 400, message: res.message || (res.success ? '删除成功' : '删除失败'), data: res.data ?? res }
      }
    }
    return { code: 200, message: res?.message || '删除成功', data: res?.data ?? res }
  })
};

/**
 * 上传编辑后的Excel文件（保存修改）
 * @param {FormData} formData 包含Excel文件的表单数据
 */
export const uploadExcel = (formData) => {
  return request({
    // 对应：POST /api/excel/upload
    url: '/api/excel/upload',
    method: 'post',
    data: formData,
    headers: { 
      'Content-Type': 'multipart/form-data' // 上传文件必须的请求头
    },
    timeout: 30000 // 上传文件超时时间延长至30秒
  }).then(res => {
    if (res && typeof res === 'object') {
      if ('code' in res) return res
      if ('success' in res) {
        return { code: res.success ? 200 : 400, message: res.message || (res.success ? '上传成功' : '上传失败'), data: res.data ?? res }
      }
    }
    return { code: 200, message: res?.message || '上传成功', data: res?.data ?? res }
  })
};
/**
 * 导出指定文件的所有项目字段（新接口）
 * @param {string} fileId
 文件ID
 * @param {Array} projectNos
 项目编号列表
 */
export const exportAllFieldsByFile = (fileId, projectNos) => {
  return request({
    url: '/newfeature/inspection/export/table',
    method: 'post',
    data: {
      fileId: fileId,
      projectNos:
 projectNos
    },
    responseType: 'blob' // 接收文件流（Excel）
  });
};