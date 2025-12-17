package com.example.medical.entity;

import lombok.Data;
import java.util.Date;
import com.alibaba.excel.annotation.ExcelProperty;

@Data
public class ExcelStandardInfo {
    private Long id;
    private Long fileId;

    @ExcelProperty(index = 0)  // A列：字段名
    private String fieldName;

    @ExcelProperty(index = 1)  // B列：字段值
    private String fieldValue;

    // 数据库字段
    private String standardNo;
    private String standardName;
    private String englishName;
    private String isoStandardRef;
    private String publishDate;
    private String implementDate;

    private Date createTime;
}