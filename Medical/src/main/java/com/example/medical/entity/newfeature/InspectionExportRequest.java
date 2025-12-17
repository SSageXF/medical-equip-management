package com.example.medical.entity.newfeature;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;

/**
 * 导出请求参数（含fileId和项目编号列表）
 */
@Data
public class InspectionExportRequest {
    @NotNull(message = "fileId不能为空")
    private Long fileId;  // 新增：指定文件ID

    @NotEmpty(message = "项目编号列表不能为空")
    private List<String> projectNos;  // 项目编号列表
}