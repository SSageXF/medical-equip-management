package com.example.medical.dto.newfeature;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 纵向展示DTO：左列字段名，右列字段值
 */
@Data
@AllArgsConstructor  // 方便创建对象
public class InspectionVerticalDTO {
    // 左列：字段名（如“标准编号”）
    @ExcelProperty(index = 0)  // 固定第0列
    private String fieldName;

    // 右列：字段值（如“GB 15810-2019”）
    @ExcelProperty(index = 1)  // 固定第1列
    private String fieldValue;
}