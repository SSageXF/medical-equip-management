// medical/dto/newfeature/ExportProjectDTO.java
package com.example.medical.dto.newfeature;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class ExportProjectDTO {
    // 用于内部处理的fileId，不导出
    private Long fileId;

    @ExcelProperty("项目编号")
    private String projectNo;

    @ExcelProperty("项目名称")
    private String projectName;

    @ExcelProperty("项目要求")
    private String projectRequirement;

    @ExcelProperty("使用设备")
    private String useEquipment;

    @ExcelProperty("项目方法")
    private String projectMethod;

    @ExcelProperty("标准编号")
    private String standardNo;

    @ExcelProperty("标准名称")
    private String standardName;
}