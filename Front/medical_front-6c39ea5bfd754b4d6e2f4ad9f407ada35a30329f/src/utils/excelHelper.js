import ExcelJS from 'exceljs';

const getLuckyCellValue = (cell) => {
  if (cell == null) return null;
  if (typeof cell !== 'object') return cell;

  // Luckysheet 常见结构：cell.v 可能是 { v: 原始值, m: 展示值, ct: ... }
  if ('v' in cell) {
    const v = cell.v;
    if (v == null) return null;
    if (typeof v === 'object') {
      if ('v' in v) return v.v;
      if ('m' in v) return v.m;
      return v;
    }
    return v;
  }

  // 兜底字段
  if ('m' in cell) return cell.m;
  if ('value' in cell) return cell.value;
  return null;
};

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
  
  // 遍历每个工作表处理（Luckysheet 的 sheet.data 通常是二维数组：data[row][col] = cellObject）
  luckyData.forEach((sheet, sheetIndex) => {
    const worksheet = workbook.addWorksheet(sheet?.name || `Sheet${sheetIndex + 1}`);

    // 列宽：优先使用 sheet.collen（对象：{colIndex: px}）
    const colLen = sheet?.collen || sheet?.config?.columnlen;
    if (colLen && typeof colLen === 'object') {
      Object.entries(colLen).forEach(([k, width]) => {
        const colIdx = Number(k);
        if (Number.isFinite(colIdx) && width) {
          worksheet.getColumn(colIdx + 1).width = Math.max(5, Number(width) / 7);
        }
      });
    }

    // 行高：优先使用 sheet.rowlen（对象：{rowIndex: px}）
    const rowLen = sheet?.rowlen || sheet?.config?.rowlen;
    if (rowLen && typeof rowLen === 'object') {
      Object.entries(rowLen).forEach(([k, height]) => {
        const rowIdx = Number(k);
        if (Number.isFinite(rowIdx) && height) {
          worksheet.getRow(rowIdx + 1).height = Math.max(15, Number(height) / 1.2);
        }
      });
    }

    const data = sheet?.data;
    if (!data) return;

    // 兼容 data 为二维数组 或 行对象映射
    if (Array.isArray(data)) {
      data.forEach((row, r) => {
        if (Array.isArray(row)) {
          row.forEach((cell, c) => {
            const value = getLuckyCellValue(cell);
            if (value !== null && value !== undefined) {
              worksheet.getCell(r + 1, c + 1).value = value;
            }
          });
        } else if (row && typeof row === 'object') {
          Object.entries(row).forEach(([ck, cell]) => {
            const c = Number(ck);
            if (!Number.isFinite(c)) return;
            const value = getLuckyCellValue(cell);
            if (value !== null && value !== undefined) {
              worksheet.getCell(r + 1, c + 1).value = value;
            }
          });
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