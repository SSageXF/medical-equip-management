package com.example.medical.entity.newfeature;

import lombok.Data;
import java.util.List;

/**
 * 导出响应结果（返回fileId和项目编号）
 */
@Data
public class InspectionExportResponse {
    private Long fileId;  // 导出文件的file_id
    private List<String> projectNos;  // 本次导出的项目编号
    private String message;  // 提示信息
}