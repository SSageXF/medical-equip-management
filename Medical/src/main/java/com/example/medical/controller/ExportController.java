package com.example.medical.controller;

import com.example.medical.service.ExportService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

@Slf4j
@RestController
@RequestMapping("/api/excel")
public class ExportController {

    @Autowired
    private ExportService exportService;

    /**
     * 导出 Excel（返回二进制流，不触发下载）
     * GET /api/excel/export/{fileId}
     */
    @GetMapping("/export/{fileId}")
    public ResponseEntity<byte[]> exportExcel(@PathVariable Long fileId) {
        try {
            log.info("收到导出Excel请求，fileId: {}", fileId);

            ByteArrayOutputStream bos = exportService.exportByFileId(fileId);
            byte[] bytes = bos.toByteArray();

            if (bytes == null || bytes.length == 0) {
                log.warn("导出Excel结果为空，fileId: {}", fileId);
                return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
            }

            log.info("Excel导出成功，fileId: {}, 文件大小: {} bytes", fileId, bytes.length);

            // 只设置 Content-Type，不设置 Content-Disposition，前端可以自行处理二进制流
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .contentLength(bytes.length)
                    .body(bytes);

        } catch (Exception e) {
            log.error("导出Excel失败，fileId: {}", fileId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(("导出失败: " + e.getMessage()).getBytes(StandardCharsets.UTF_8));
        }
    }

    /**
     * 健康检查接口
     * GET /api/excel/export/health
     */
    @GetMapping("/export/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Excel Export Service is running");
    }
}

