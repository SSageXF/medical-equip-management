package com.example.medical.entity;

import lombok.Data;
import java.util.Date;

@Data
public class ExcelTestMethod {
    private Long id;
    private Long fileId;
    private String projectNo;      // 项目编号（如5, 5.1）
    private String projectName;    // 项目名称
    private String testMethod;     // 试验方法
    private Date createTime;
}