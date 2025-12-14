package com.example.medical.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

/**
 * 术语和定义导出 DTO
 * 只包含导出需要的三个字段：项目编号、术语、定义
 */
@Data
public class TermDefinitionExportDTO {
    
    @ExcelProperty("项目编号")
    private String termNo;
    
    @ExcelProperty("术语")
    private String termName;
    
    @ExcelProperty("定义")
    private String definition;
}

