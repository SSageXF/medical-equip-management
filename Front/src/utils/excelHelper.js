import ExcelJS from 'exceljs';

/**
 * 将Luckysheet编辑后的数据转换为Excel Blob
 * @param {Array} luckyData Luckysheet.getAllSheets() 返回的工作表数据
 * @returns {Blob} Excel文件Blob对象
 */
export const transformLuckyToExcel = async (luckyData) => {
  if (!luckyData || luckyData.length === 0) {
    throw new Error('无有效工作表数据');
  }

  const workbook = new ExcelJS.Workbook();
  
  // 遍历每个工作表处理
  luckyData.forEach(sheet => {
    // 创建工作表（使用Luckysheet的工作表名称）
    const worksheet = workbook.addWorksheet(sheet.name || `Sheet${sheet.index + 1}`);
    
    // 设置列宽（Luckysheet宽度单位转Excel单位）
    if (sheet.cols && sheet.cols.length > 0) {
      sheet.cols.forEach(col => {
        if (col.col_idx !== undefined && col.width) {
          worksheet.getColumn(col.col_idx + 1).width = Math.max(5, col.width / 7); // 单位转换，最小宽度5
        }
      });
    }
    
    // 填充单元格数据
    if (sheet.data && sheet.data.length > 0) {
      sheet.data.forEach(row => {
        if (row.cells && row.cells.length > 0) {
          // 提取单元格值
          const cellValues = row.cells.map(cell => cell?.v || '');
          const excelRow = worksheet.addRow(cellValues);
          // 设置行高（Luckysheet行高转Excel单位）
          if (row.height) {
            excelRow.height = Math.max(15, row.height / 1.2); // 单位转换，最小高度15
          }
        } else {
          // 空行补充
          worksheet.addRow([]);
        }
      });
    }
  });

  // 将工作簿转换为Blob
  const buffer = await workbook.xlsx.writeBuffer();
  return new Blob([buffer], {
    type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
  });
};

/**
 * 下载文件（复用原有下载逻辑）
 * @param {Blob} blob 文件Blob对象
 * @param {string} fileName 下载文件名
 */
export const downloadFile = (blob, fileName) => {
  if (!blob) {
    console.error('下载失败：无有效文件Blob');
    return;
  }
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = fileName || '文件.xlsx';
  document.body.appendChild(a);
  a.click();
  document.body.removeChild(a);
  URL.revokeObjectURL(url); // 释放URL对象
};