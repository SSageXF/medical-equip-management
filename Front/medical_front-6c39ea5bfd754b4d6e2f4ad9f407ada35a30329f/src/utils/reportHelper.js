/**
 * 报表中心通用工具函数
 * 职责：复用性高的业务逻辑（数据分组、文件下载等）
 */

/**
 * 项目数据按fileId分组（适配UI展示）
 * @param {Array} rawData - 原始项目列表（接口返回/模拟数据）
 * @returns {Array} 分组后的标准列表
 */
export const groupProjectByFileId = (rawData) => {
  const grouped = rawData.reduce((acc, item) => {
    const key = item.fileId;
    if (!acc[key]) {
      acc[key] = {
        fileId: item.fileId,
        standard_no: item.standardNo,
        standard_name: item.standardName,
        import_time: item.importTime || '2025-01-15', // 兼容模拟/真实数据
        showItems: false,
        items: []
      };
    }
    // 字段映射（适配模板的下划线命名）
    acc[key].items.push({
      ...item,
      project_no: item.projectNo,
      project_name: item.projectName
    });
    return acc;
  }, {});
  return Object.values(grouped);
};

/**
 * 通用文件下载函数
 * @param {Blob} blob - 文件Blob对象
 * @param {string} fileName - 下载文件名
 */
export const downloadFile = (blob, fileName) => {
  const url = window.URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = url;
  link.download = `${fileName}.xlsx`;
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
  window.URL.revokeObjectURL(url);
};