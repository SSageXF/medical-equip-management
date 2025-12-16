package com.example.medical.controller;

import com.example.medical.dto.TechnicalRequirementRequestDTO;
import com.example.medical.service.TechnicalRequirementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;

@RestController
@RequestMapping("/api")
public class TechnicalRequirementController {

    @Autowired
    private TechnicalRequirementService technicalRequirementService;

    /**
     * 导出医疗器械产品技术要求Word文档
     * 接口地址: POST /api/export_technical_requirement
     *
     * @param requestDTO 技术要求请求参数
     * @return Word文档响应
     */
    @PostMapping("/export_technical_requirement")
    public ResponseEntity<byte[]> exportTechnicalRequirement(@RequestBody TechnicalRequirementRequestDTO requestDTO) {
        try {
            // 1. 记录请求日志
            logRequestInfo(requestDTO);

            // 2. 参数校验
            if (requestDTO == null) {
                return createErrorResponse(400, "请求参数不能为空");
            }

            if (requestDTO.getProductInfo() == null) {
                return createErrorResponse(400, "产品信息不能为空");
            }

            if (requestDTO.getProductInfo().getName() == null || requestDTO.getProductInfo().getName().trim().isEmpty()) {
                return createErrorResponse(400, "产品名称不能为空");
            }

            // 3. 生成Word文档
            System.out.println("开始生成Word文档...");
            byte[] wordBytes = technicalRequirementService.exportTechnicalRequirement(requestDTO);
            System.out.println("Word文档生成成功，大小: " + wordBytes.length + " 字节");

            // 4. 生成响应文件名
            String downloadFileName = generateDownloadFileName(requestDTO);
            System.out.println("下载文件名: " + downloadFileName);

            // 5. 设置响应头
            HttpHeaders headers = new HttpHeaders();

            // 设置正确的Word文档MIME类型
            headers.setContentType(MediaType.parseMediaType(
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            ));

            // 使用ContentDisposition构建器，正确处理中文文件名
            ContentDisposition contentDisposition = ContentDisposition.attachment()
                    .filename(downloadFileName, StandardCharsets.UTF_8)
                    .build();
            headers.setContentDisposition(contentDisposition);

            // 设置内容长度
            headers.setContentLength(wordBytes.length);

            // 添加调试信息
            headers.add("X-Document-Size", String.valueOf(wordBytes.length));
            headers.add("X-File-Name", downloadFileName);
            headers.add("X-Generated-At", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(wordBytes);

        } catch (IllegalArgumentException e) {
            System.err.println("参数错误: " + e.getMessage());
            return createErrorResponse(400, e.getMessage());

        } catch (Exception e) {
            System.err.println("导出Word文档失败: " + e.getMessage());
            e.printStackTrace();
            return createErrorResponse(500, "导出失败: " + e.getMessage());
        }
    }

    /**
     * 记录请求信息
     */
    private void logRequestInfo(TechnicalRequirementRequestDTO requestDTO) {
        System.out.println("=== 收到导出请求 ===");
        System.out.println("请求时间: " + new Date());

        if (requestDTO.getProductInfo() != null) {
            System.out.println("产品名称: " + requestDTO.getProductInfo().getName());
            System.out.println("产品型号: " + requestDTO.getProductInfo().getModelSpecification());
        }

        System.out.println("性能指标数量: " + (requestDTO.getPerformanceIndicators() != null ? requestDTO.getPerformanceIndicators().size() : 0));
        System.out.println("检验方法数量: " + (requestDTO.getTestMethods() != null ? requestDTO.getTestMethods().size() : 0));
        System.out.println("术语数量: " + (requestDTO.getTerms() != null ? requestDTO.getTerms().size() : 0));
        System.out.println("附录数量: " + (requestDTO.getAppendixes() != null ? requestDTO.getAppendixes().size() : 0));
    }

    /**
     * 生成下载文件名
     */
    private String generateDownloadFileName(TechnicalRequirementRequestDTO requestDTO) {
        StringBuilder fileName = new StringBuilder();

        // 使用产品名称
        if (requestDTO.getProductInfo() != null && requestDTO.getProductInfo().getName() != null) {
            String productName = requestDTO.getProductInfo().getName().trim();
            // 清理非法字符
            productName = productName.replaceAll("[\\\\/:*?\"<>|]", "_");
            fileName.append(productName);
        } else {
            fileName.append("医疗器械技术要求");
        }

        // 添加时间戳
        fileName.append("_")
                .append(new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()))
                .append(".docx");

        return fileName.toString();
    }

    /**
     * 创建错误响应
     */
    private ResponseEntity<byte[]> createErrorResponse(int code, String message) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String jsonResponse = String.format("{\"code\":%d,\"message\":\"%s\",\"timestamp\":\"%s\"}",
                code,
                message,
                new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));

        return ResponseEntity.status(code)
                .headers(headers)
                .body(jsonResponse.getBytes(StandardCharsets.UTF_8));
    }
}