package com.example.medical.controller;

import com.example.medical.dto.ExcelImportResult;
import com.example.medical.service.ExcelImportService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/excel")
public class ExcelImportController {

    @Autowired
    private ExcelImportService excelImportService;

    /**
     * 上传并导入Excel文件
     * POST /api/excel/upload
     * Content-Type: multipart/form-data
     */
    @PostMapping("/upload")
    public Map<String, Object> uploadExcel(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "uploaderId", defaultValue = "1") Long uploaderId) {

        Map<String, Object> result = new HashMap<>();

        try {
            log.info("开始导入Excel文件: {}, 大小: {} bytes, 上传人ID: {}",
                    file.getOriginalFilename(), file.getSize(), uploaderId);

            ExcelImportResult importResult = excelImportService.importExcelFile(file, uploaderId);

            result.put("success", importResult.isSuccess());
            result.put("message", importResult.getMessage());
            result.put("data", importResult);

            if (importResult.isSuccess()) {
                result.put("fileId", importResult.getFileId());
                result.put("standardNo", importResult.getStandardNo());
                result.put("standardName", importResult.getStandardName());
                result.put("importCount", importResult.getImportCount());
                result.put("totalCount", importResult.getTotalCount());
                result.put("summary", importResult.toSummaryString());

                log.info("Excel导入成功: {}", importResult.toSummaryString());
            } else {
                log.error("Excel导入失败: {}", importResult.getMessage());
            }

        } catch (Exception e) {
            log.error("上传Excel文件失败", e);
            result.put("success", false);
            result.put("message", "上传失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 获取导入结果
     * GET /api/excel/import-result/{fileId}
     */
    @GetMapping("/import-result/{fileId}")
    public Map<String, Object> getImportResult(@PathVariable Long fileId) {
        Map<String, Object> result = new HashMap<>();

        try {
            ExcelImportResult importResult = excelImportService.getImportResult(fileId);

            result.put("success", true);
            result.put("data", importResult);
            result.put("summary", importResult.toSummaryString());

        } catch (Exception e) {
            log.error("获取导入结果失败", e);
            result.put("success", false);
            result.put("message", "获取导入结果失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 健康检查接口
     * GET /api/excel/health
     */
    @GetMapping("/health")
    public Map<String, Object> healthCheck() {
        Map<String, Object> result = new HashMap<>();
        result.put("status", "UP");
        result.put("service", "Excel Import Service");
        result.put("timestamp", System.currentTimeMillis());
        return result;
    }
}