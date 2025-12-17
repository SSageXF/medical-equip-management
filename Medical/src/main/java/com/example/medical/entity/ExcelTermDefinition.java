package com.example.medical.entity;

import lombok.Data;
import java.util.Date;
import com.alibaba.excel.annotation.ExcelProperty;

@Data
public class ExcelTermDefinition {
    private Long id;
    private Long fileId;

    @ExcelProperty("项目编号")
    private String termNo;

    @ExcelProperty("术语")
    private String termName;

    @ExcelProperty("定义")
    private String definition;

    private Date createTime;
    private Integer sortOrder;
}