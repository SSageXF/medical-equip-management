package com.example.medical.controller;

import com.example.medical.service.WordExportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
public class WordExportController {

    @Autowired
    private WordExportService wordExportService;

    /**
     * 导出Word文档
     * @param request 请求参数
     * @return Word文档响应
     */
    @PostMapping("/api/export_word")
    public ResponseEntity<?> exportWord(@RequestBody Map<String, Object> request) {
        try {
            // 打印传入的参数，用于调试
            System.out.println("Received exportWord request parameters: " + request);
            // 参数解析与默认值处理
            String standardNo = (String) request.get("standard_no");
            String exportType = (String) request.getOrDefault("export_type", "standard");
            String fileFormat = (String) request.getOrDefault("file_format", "docx");
            String customTitle = (String) request.getOrDefault("custom_title", "");
            List<String> selectedContents = (List<String>) request.getOrDefault("selected_contents", List.of());
            Object selectedFieldsObj = request.get("selected_fields");
            // 直接使用前端传入的Map<String, List<String>>格式的selectedFields参数
            Map<String, List<String>> selectedFields = new HashMap<>();
            if (selectedFieldsObj instanceof Map) {
                selectedFields = (Map<String, List<String>>) selectedFieldsObj;
            }

            // 1. 核心参数校验
            if (standardNo == null || standardNo.trim().isEmpty()) {
                return createErrorResponse(400, "标准编号不能为空");
            }

            // 2. 导出类型校验
            if (!"standard".equals(exportType) && !"custom".equals(exportType)) {
                return createErrorResponse(400, "导出类型无效，只能是'standard'或'custom'");
            }

            // 3. 文件格式校验
            if (!"docx".equals(fileFormat)) {
                return createErrorResponse(400, "文件格式不支持，当前仅支持docx格式");
            }

            // 4. 自定义导出时的参数校验
            if ("custom".equals(exportType)) {
                if (selectedContents == null || selectedContents.isEmpty()) {
                    return createErrorResponse(400, "自定义导出时必须选择至少一项内容");
                }
                // 可选：可以根据实际业务需求，对selectedFields进行校验
            }

            // 调用服务层导出Word文档
            byte[] wordContent = wordExportService.exportWord(
                    standardNo, exportType, fileFormat, customTitle, selectedContents, selectedFields);

            // 生成响应文件名
            String fileName = generateFileName(standardNo, exportType, customTitle);

            // 设置响应头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document"));
            headers.setContentDispositionFormData("attachment", new String(fileName.getBytes(StandardCharsets.UTF_8), StandardCharsets.ISO_8859_1));
            headers.setContentLength(wordContent.length);

            // 可选：添加缓存控制头
            headers.setCacheControl("no-cache, no-store, must-revalidate");
            headers.setPragma("no-cache");
            headers.setExpires(0);

            return ResponseEntity.ok().headers(headers).body(wordContent);

        } catch (IllegalArgumentException e) {
            // 处理业务逻辑异常（如参数格式错误、业务规则违反等）
            return createErrorResponse(400, e.getMessage());

        } catch (RuntimeException e) {
            // 处理运行时异常（如服务层业务异常）
            return createErrorResponse(500, "导出失败：" + e.getMessage());

        } catch (Exception e) {
            // 处理其他未知异常
            e.printStackTrace(); // 建议在生产环境中使用日志框架记录
            return createErrorResponse(500, "服务器内部错误，请稍后重试");
        }
    }

    /**
     * 获取可用字段信息
     * @param request 请求参数
     * @return 可用字段响应
     */
    @PostMapping("/api/get_available_fields")
    public Map<String, Object> getAvailableFields(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();

        try {
            String standardNo = request.get("standard_no");

            if (standardNo == null || standardNo.trim().isEmpty()) {
                response.put("code", 400);
                response.put("message", "标准编号不能为空");
                response.put("data", null);
                return response;
            }

            // 这里可以根据需要实现获取可用字段的逻辑
            // 例如，可以从文档结构服务或数据库中获取字段信息
            Map<String, Object> fields = new HashMap<>();
            // 假设这里实现了获取可用字段的逻辑
            // fields = documentStructureService.getAvailableFields(standardNo);

            response.put("code", 200);
            response.put("message", "查询成功");
            response.put("data", fields);

        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取可用字段失败：" + e.getMessage());
            response.put("data", null);
        }

        return response;
    }

    /**
     * 生成导出文件名
     * @param standardNo 标准编号
     * @param exportType 导出类型
     * @param customTitle 自定义标题
     * @return 格式化后的文件名
     */
    private String generateFileName(String standardNo, String exportType, String customTitle) {
        StringBuilder fileName = new StringBuilder(standardNo);

        if ("custom".equals(exportType) && customTitle != null && !customTitle.trim().isEmpty()) {
            // 自定义导出且有标题时，添加标题信息
            fileName.append("_").append(customTitle.trim().replaceAll("[^a-zA-Z0-9\\u4e00-\\u9fa5]", "_"));
        }

        // 添加时间戳和随机字符串，避免文件名冲突
        fileName.append("_").append(System.currentTimeMillis())
                .append("_").append(UUID.randomUUID().toString().substring(0, 8))
                .append(".docx");

        return fileName.toString();
    }

    /**
     * 创建统一的错误响应
     * @param code 错误码
     * @param message 错误信息
     * @return ResponseEntity错误响应
     */
    private ResponseEntity<byte[]> createErrorResponse(int code, String message) {
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("code", code);
        errorResponse.put("message", message);
        errorResponse.put("data", null);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String jsonResponse = String.format("{\"code\":%d,\"message\":\"%s\",\"data\":null}", code, message);
        return ResponseEntity.status(code).headers(headers).body(jsonResponse.getBytes(StandardCharsets.UTF_8));
    }
}