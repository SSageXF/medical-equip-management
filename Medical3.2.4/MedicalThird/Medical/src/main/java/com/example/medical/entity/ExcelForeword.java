package com.example.medical.entity;

import lombok.Data;
import java.util.Date;

@Data
public class ExcelForeword {
    private Long id;
    private Long fileId;
    private String forewordContent;     // 前言内容
    private String introduction;        // 引言内容
    private String scopeContent;        // 范围内容
    private String normativeReferences; // 规范性引用文件
    private String namingContent;       // 命名内容
    private Date createTime;
}