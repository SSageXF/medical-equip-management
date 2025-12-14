package com.example.medical.dto;

import lombok.Data;
import java.util.HashMap;
import java.util.Map;

@Data
public class ExcelImportResult {
    private boolean success;
    private String message;
    private Long fileId;
    private String standardNo;
    private String standardName;
    private Map<String, Integer> importCount = new HashMap<>(); // 各表导入数量

    public ExcelImportResult() {
    }

    public ExcelImportResult(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public void addImportCount(String tableName, int count) {
        importCount.put(tableName, count);
    }

    public int getTotalCount() {
        return importCount.values().stream().mapToInt(Integer::intValue).sum();
    }

    public String toSummaryString() {
        StringBuilder sb = new StringBuilder();
        sb.append("导入").append(success ? "成功" : "失败").append(": ");
        sb.append(message).append("\n");

        if (standardNo != null) {
            sb.append("标准编号: ").append(standardNo).append("\n");
        }
        if (standardName != null) {
            sb.append("标准名称: ").append(standardName).append("\n");
        }

        if (!importCount.isEmpty()) {
            sb.append("导入统计:\n");
            for (Map.Entry<String, Integer> entry : importCount.entrySet()) {
                sb.append("  ").append(entry.getKey()).append(": ").append(entry.getValue()).append("条\n");
            }
            sb.append("总计: ").append(getTotalCount()).append("条数据");
        }

        return sb.toString();
    }
}