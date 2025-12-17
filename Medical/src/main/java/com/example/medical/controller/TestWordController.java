package com.example.medical.controller;

import com.example.medical.service.TestWordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;

@RestController
@RequestMapping("/api/word")
public class TestWordController {

    @Autowired
    private TestWordService testWordService;

    /**
     * 简单测试接口 - 生成并下载Word文档
     * POST请求，不需要任何参数
     * 接口地址: POST /api/word/download
     */
    @PostMapping("/download")
    public ResponseEntity<byte[]> downloadTestWord() {
        System.out.println("=== 收到Word下载请求 ===");

        try {
            // 1. 生成Word文档
            byte[] wordBytes = testWordService.generateSimpleWord();

            // 2. 检查生成结果
            if (wordBytes == null || wordBytes.length == 0) {
                System.err.println("错误: Word字节数组为空");
                return ResponseEntity.internalServerError()
                        .body("文档生成失败".getBytes());
            }

            System.out.println("Word文档大小: " + wordBytes.length + " 字节");

            // 3. 设置响应头 - 这是关键！
            HttpHeaders headers = new HttpHeaders();

            // 方法1: 使用正确的Word文档MIME类型
            headers.setContentType(MediaType.parseMediaType(
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            ));

            // 方法2: 如果方法1不行，尝试这个
            // headers.setContentType(new MediaType("application", "vnd.openxmlformats-officedocument.wordprocessingml.document"));

            // 设置文件名（处理中文编码）
            String fileName = "测试文档_" +
                    new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) +
                    ".docx";

            // 使用ContentDisposition构建器
            ContentDisposition contentDisposition = ContentDisposition.attachment()
                    .filename(fileName, StandardCharsets.UTF_8)
                    .build();
            headers.setContentDisposition(contentDisposition);

            // 添加额外的调试头
            headers.add("X-Document-Size", String.valueOf(wordBytes.length));
            headers.add("X-Generated-At", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));

            // 4. 返回响应
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(wordBytes);

        } catch (Exception e) {
            System.err.println("接口异常: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                    .body(("服务异常: " + e.getMessage()).getBytes());
        }
    }
}