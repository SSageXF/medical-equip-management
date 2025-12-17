package com.example.medical.service;

import org.apache.poi.xwpf.usermodel.*;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

@Service
public class TestWordService {

    /**
     * 生成一个简单的测试Word文档
     * 不依赖任何参数，完全硬编码
     */
    public byte[] generateSimpleWord() {
        System.out.println("=== 开始生成简单测试Word文档 ===");

        XWPFDocument document = new XWPFDocument();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        try {
            // 1. 添加大标题
            XWPFParagraph titlePara = document.createParagraph();
            titlePara.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun titleRun = titlePara.createRun();  // 修正：先创建Run
            titleRun.setText("测试Word文档");
            titleRun.setBold(true);
            titleRun.setFontSize(20);
            titleRun.setFontFamily("宋体");

            // 2. 添加生成时间
            XWPFParagraph timePara = document.createParagraph();
            timePara.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun timeRun = timePara.createRun();
            timeRun.setText("生成时间: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
            timeRun.setFontSize(10);
            timeRun.setColor("808080");

            // 3. 添加空行
            document.createParagraph();

            // 4. 添加正文段落
            XWPFParagraph contentPara = document.createParagraph();
            XWPFRun contentRun = contentPara.createRun();
            contentRun.setText("这是一个测试Word文档，用于验证POI和Spring Boot的文件导出功能。");
            contentRun.setFontSize(12);
            contentRun.setFontFamily("宋体");

            // 5. 添加另一个段落
            XWPFParagraph contentPara2 = document.createParagraph();
            XWPFRun contentRun2 = contentPara2.createRun();
            contentRun2.setText("这是第二个段落，包含一些中文内容。测试文档生成是否正常。");
            contentRun2.setFontSize(12);
            contentRun2.setFontFamily("宋体");

            // 6. 创建一个简单的表格
            document.createParagraph(); // 空行

            XWPFTable table = document.createTable(4, 3);

            // 设置表头
            table.getRow(0).getCell(0).setText("序号");
            table.getRow(0).getCell(1).setText("项目");
            table.getRow(0).getCell(2).setText("数量");

            // 设置数据
            table.getRow(1).getCell(0).setText("1");
            table.getRow(1).getCell(1).setText("测试项目A");
            table.getRow(1).getCell(2).setText("100");

            table.getRow(2).getCell(0).setText("2");
            table.getRow(2).getCell(1).setText("测试项目B");
            table.getRow(2).getCell(2).setText("200");

            table.getRow(3).getCell(0).setText("3");
            table.getRow(3).getCell(1).setText("测试项目C");
            table.getRow(3).getCell(2).setText("300");

            // 7. 添加文档结尾
            document.createParagraph();

            XWPFParagraph endPara = document.createParagraph();
            endPara.setAlignment(ParagraphAlignment.RIGHT);
            XWPFRun endRun = endPara.createRun();
            endRun.setText("文档生成完成");
            endRun.setFontSize(12);
            endRun.setBold(true);
            endRun.setColor("FF0000");

            // 8. 写入字节数组
            document.write(baos);
            byte[] result = baos.toByteArray();

            // 9. 打印调试信息
            System.out.println("生成的Word文档大小: " + result.length + " 字节");
            System.out.println("段落数量: " + document.getParagraphs().size());
            System.out.println("表格数量: " + document.getTables().size());

            // 10. 保存到本地用于检查
            saveDebugFile(result);

            return result;

        } catch (Exception e) {
            System.err.println("生成Word文档失败: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("生成Word文档失败", e);
        } finally {
            try {
                if (document != null) {
                    document.close();
                }
                if (baos != null) {
                    baos.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 保存调试文件
     */
    private void saveDebugFile(byte[] bytes) {
        try {
            // 生成唯一的文件名
            String fileName = "test_debug_" + System.currentTimeMillis() + ".docx";

            // 保存到当前目录
            try (FileOutputStream fos = new FileOutputStream(fileName)) {
                fos.write(bytes);
            }

            System.out.println("调试文件已保存: " + fileName);
            System.out.println("调试文件路径: " + new java.io.File(fileName).getAbsolutePath());

            // 检查文件大小
            java.io.File file = new java.io.File(fileName);
            if (file.exists()) {
                long fileSize = file.length();
                System.out.println("文件实际大小: " + fileSize + " 字节");

                if (fileSize < 5000) {
                    System.err.println("警告: 文件过小，可能没有内容");
                } else {
                    System.out.println("✓ 文件大小正常");
                }
            }

        } catch (Exception e) {
            System.err.println("保存调试文件失败: " + e.getMessage());
        }
    }
}