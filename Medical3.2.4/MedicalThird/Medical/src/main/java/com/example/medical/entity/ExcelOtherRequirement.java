package com.example.medical.entity;

import lombok.Data;
import java.util.Date;
import com.alibaba.excel.annotation.ExcelProperty;

@Data
public class ExcelOtherRequirement {
    private Long id;
    private Long fileId;

    @ExcelProperty("项目编号")
    private String projectNo;

    @ExcelProperty("项目名称")
    private String projectName;

    @ExcelProperty("项目要求")
    private String projectRequirement;

    private String requirementType; // 要求类型（包装/标志/贮存等）
    private Date createTime;
    private Integer sortOrder;
}