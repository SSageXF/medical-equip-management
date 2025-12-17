package com.example.medical.dto.newfeature;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

/**
 * 检验项目导出DTO（匹配目标Excel格式）
 */
@Data
public class InspectionExportDTO {

    // 列1：标准编号
    @ExcelProperty(value = "标准编号", index = 0)
    private String standardNo;

    // 列2：标准名称
    @ExcelProperty(value = "标准名称", index = 1)
    private String standardName;

    // 列3：项目条款（对应原projectNo）
    @ExcelProperty(value = "项目条款", index = 2)
    private String projectNo;

    // 列4：项目名称
    @ExcelProperty(value = "项目名称", index = 3)
    private String projectName;

    // 列5：项目要求
    @ExcelProperty(value = "项目要求", index = 4)
    private String projectRequirement;

    // 列6：使用设备
    @ExcelProperty(value = "使用设备", index = 5)
    private String useEquipment;

    // 列7：项目方法（需显示“附录X全文”格式）
    @ExcelProperty(value = "项目方法", index = 6)
    private String projectMethod;

    // 列8：注意事项（暂空，预留字段）
    @ExcelProperty(value = "注意事项", index = 7)
    private String notes;
}