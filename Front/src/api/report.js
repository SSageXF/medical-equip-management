// src/api/report.js
import request from '@/api/request';

// ---------------- 原有接口（完全保留逻辑） ----------------
/**
 * 获取所有项目列表（按标准分组）
 * @param {string} fileId 可选：指定文件ID筛选
 */
export const getProjectList = (fileId) => {
  return request({
    url: '/excel/project/list',
    method: 'get',
    params: fileId ? { fileId } : {} // 可选参数：fileId
  });
};

/**
 * 导出选中的项目
 * @param {Array} selectedItems 包含fileId和projectNo的选中项数组
 */
export const exportSelectedProjects = (selectedItems) => {
  return request({
    url: '/api/excel/export/selected',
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
    // 对应：GET /api/excel/export/{fileId}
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
    // 注意：后端路径不带 /api 前缀；本项目 dev 通过 baseURL='/api' + proxy rewrite 转发到真实后端
    url: `/error/deletefile/${fileId}`,
    method: 'delete'
  });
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
  });
};