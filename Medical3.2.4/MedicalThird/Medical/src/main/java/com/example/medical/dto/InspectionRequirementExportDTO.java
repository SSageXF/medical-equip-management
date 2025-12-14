package com.example.medical.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

/**
 * 检验要求导出 DTO
 * 只包含导出需要的三个字段：项目编号、项目名称、项目要求
 */
@Data
public class InspectionRequirementExportDTO {
    
    @ExcelProperty("项目编号")
    private String projectNo;
    
    @ExcelProperty("项目名称")
    private String projectName;
    
    @ExcelProperty("项目要求")
    private String projectRequirement;
}

