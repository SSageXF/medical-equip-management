package com.example.medical.entity;

import lombok.Data;
import java.util.Date;
import com.alibaba.excel.annotation.ExcelProperty;

@Data
public class ExcelInspectionRequirement {
    private Long id;
    private Long fileId;

    @ExcelProperty("项目编号")
    private String projectNo;

    @ExcelProperty("项目名称")
    private String projectName;

    @ExcelProperty("项目要求")
    private String projectRequirement;

    private String clauseType;      // 条款类型（物理要求/化学要求/生物要求）
    private String parentProjectNo; // 父项目编号（如5.1是5.1.1的父级）
    private Date createTime;
    private Integer sortOrder;

    // 提取条款类型从项目编号
    public void extractClauseType() {
        if (projectNo != null) {
            if (projectNo.startsWith("5")) {
                this.clauseType = "物理要求";
            } else if (projectNo.startsWith("6")) {
                this.clauseType = "化学要求";
            } else if (projectNo.startsWith("7")) {
                this.clauseType = "生物要求";
            }
        }
    }

    // 提取父项目编号
    public void extractParentProjectNo() {
        if (projectNo != null && projectNo.contains(".")) {
            String[] parts = projectNo.split("\\.");
            if (parts.length >= 2) {
                this.parentProjectNo = parts[0];
            }
            if (parts.length >= 3) {
                this.parentProjectNo = parts[0] + "." + parts[1];
            }
        }
    }
}