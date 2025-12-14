package com.example.medical.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

/**
 * 附录导出 DTO
 * 用于将附录内容导出到 Excel 的 A1 单元格
 */
@Data
public class AppendixExportDTO {
    
    @ExcelProperty(index = 0)  // A列：附录内容
    private String content;
}

