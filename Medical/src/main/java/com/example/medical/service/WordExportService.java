package com.example.medical.service;

import com.example.medical.mapper.WordExportMapper;
import org.apache.poi.xwpf.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class WordExportService {

    @Autowired
    private WordExportMapper wordExportMapper;

    /**
     * 导出Word文档
     * @param standardNo 标准号
     * @param exportType 导出类型（full/custom）
     * @param fileFormat 文件格式
     * @param customTitle 自定义标题
     * @param selectedContents 选中的内容类型
     * @param selectedFields 选中的具体字段
     * @return Word文档的字节数组
     */
    public byte[] exportWord(String standardNo, String exportType, String fileFormat,
                             String customTitle, List<String> selectedContents, Map<String, List<String>> selectedFields) {
        // 参数校验
        if (standardNo == null || standardNo.trim().isEmpty()) {
            throw new IllegalArgumentException("标准号不能为空");
        }
        if (!"docx".equals(fileFormat)) {
            throw new IllegalArgumentException("目前仅支持docx格式");
        }

        // 查询file_id
        Long fileId = null;
        try {
            fileId = wordExportMapper.getFileIdByStandardNo(standardNo);
        } catch (Exception e) {
            // 记录日志
            e.printStackTrace();
        }

        if (fileId == null) {
            // 如果fileId为null，创建一个空文档
            XWPFDocument emptyDocument = new XWPFDocument();
            try {
                XWPFParagraph paragraph = emptyDocument.createParagraph();
                XWPFRun run = paragraph.createRun();
                run.setText("未找到该标准号对应的文件信息");
                run.setFontSize(12);
                run.setFontFamily("宋体");

                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                emptyDocument.write(baos);
                return baos.toByteArray();
            } catch (IOException ex) {
                throw new RuntimeException("创建空文档失败", ex);
            } finally {
                try {
                    emptyDocument.close();
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            }
        }

        // 直接使用前端传入的Map<String, List<String>>格式的selectedFields参数，无需解析
        Map<String, List<String>> groupedFields = selectedFields;

        // 创建Word文档
        XWPFDocument document = new XWPFDocument();
        try {
            // 添加标题
            addTitle(document, customTitle, standardNo, exportType);

            // 导出各表数据
            if (selectedContents.contains("standard_info") || exportType.equals("full")) {
                exportStandardInfo(document, fileId, groupedFields.get("standard_info"), exportType);
            }
            if (selectedContents.contains("foreword") || exportType.equals("full")) {
                exportForeword(document, fileId, groupedFields.get("foreword"), exportType);
            }
            if (selectedContents.contains("term_definition") || exportType.equals("full")) {
                exportTermDefinition(document, fileId, groupedFields.get("term_definition"), exportType);
            }
            if (selectedContents.contains("inspection_requirement") || exportType.equals("full")) {
                exportInspectionRequirement(document, fileId, groupedFields.get("inspection_requirement"), exportType);
            }
            if (selectedContents.contains("other_requirement") || exportType.equals("full")) {
                exportOtherRequirement(document, fileId, groupedFields.get("other_requirement"), exportType);
            }
            if (selectedContents.contains("appendix") || exportType.equals("full")) {
                exportAppendix(document, fileId, groupedFields.get("appendix"), exportType);
            }

            // 保存文档到字节数组
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            document.write(baos);
            return baos.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("创建Word文档失败", e);
        } finally {
            try {
                document.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    // parseSelectedFields方法已移除，直接使用Controller传入的Map<String, List<String>>类型参数

    /**
     * 添加文档标题
     */
    private void addTitle(XWPFDocument document, String customTitle, String standardNo, String exportType) {
        XWPFParagraph titleParagraph = document.createParagraph();
        titleParagraph.setAlignment(ParagraphAlignment.CENTER);

        XWPFRun titleRun = titleParagraph.createRun();
        titleRun.setText(customTitle != null && !customTitle.isEmpty() ? customTitle : standardNo + " 标准文档");
        titleRun.setFontSize(16);
        titleRun.setBold(true);
        titleRun.setFontFamily("微软雅黑");

        // 添加空行
        document.createParagraph();
    }

    /**
     * 导出标准信息
     */
    private void exportStandardInfo(XWPFDocument document, Long fileId, List<String> fields, String exportType) {
        XWPFParagraph paragraph = document.createParagraph();
        XWPFRun run = paragraph.createRun();
        run.setText("一、标准信息");
        run.setFontSize(14);
        run.setBold(true);
        run.setFontFamily("微软雅黑");

        try {
            List<Map<String, Object>> dataList = wordExportMapper.getStandardInfoData(fileId, fields);
            // 如果有数据，只取第一条（假设一个file_id对应一条标准信息）
            if (dataList != null && !dataList.isEmpty()) {
                exportTableData(document, dataList.get(0), fields, exportType);
            } else {
                // 处理无数据情况
                XWPFParagraph noDataParagraph = document.createParagraph();
                XWPFRun noDataRun = noDataParagraph.createRun();
                noDataRun.setText("无数据");
                noDataRun.setFontSize(12);
                noDataRun.setFontFamily("宋体");
            }
        } catch (Exception e) {
            // 处理查询失败情况，跳过该部分数据
            XWPFParagraph errorParagraph = document.createParagraph();
            XWPFRun errorRun = errorParagraph.createRun();
            errorRun.setText("查询失败，跳过该部分数据");
            errorRun.setFontSize(12);
            errorRun.setFontFamily("宋体");
            // 记录日志
            e.printStackTrace();
        }
    }

    /**
     * 导出前言信息
     */
    private void exportForeword(XWPFDocument document, Long fileId, List<String> fields, String exportType) {
        XWPFParagraph paragraph = document.createParagraph();
        XWPFRun run = paragraph.createRun();
        run.setText("二、前言");
        run.setFontSize(14);
        run.setBold(true);
        run.setFontFamily("微软雅黑");

        try {
            List<Map<String, Object>> dataList = wordExportMapper.getForewordData(fileId, fields);
            // 如果有数据，只取第一条（假设一个file_id对应一条前言）
            if (dataList != null && !dataList.isEmpty()) {
                exportTableData(document, dataList.get(0), fields, exportType);
            } else {
                // 处理无数据情况
                XWPFParagraph noDataParagraph = document.createParagraph();
                XWPFRun noDataRun = noDataParagraph.createRun();
                noDataRun.setText("无数据");
                noDataRun.setFontSize(12);
                noDataRun.setFontFamily("宋体");
            }
        } catch (Exception e) {
            // 处理查询失败情况，跳过该部分数据
            XWPFParagraph errorParagraph = document.createParagraph();
            XWPFRun errorRun = errorParagraph.createRun();
            errorRun.setText("查询失败，跳过该部分数据");
            errorRun.setFontSize(12);
            errorRun.setFontFamily("宋体");
            // 记录日志
            e.printStackTrace();
        }
    }

    /**
     * 导出术语定义
     */
    private void exportTermDefinition(XWPFDocument document, Long fileId, List<String> fields, String exportType) {
        XWPFParagraph paragraph = document.createParagraph();
        XWPFRun run = paragraph.createRun();
        run.setText("三、术语定义");
        run.setFontSize(14);
        run.setBold(true);
        run.setFontFamily("微软雅黑");

        try {
            List<Map<String, Object>> dataList = wordExportMapper.getTermDefinitionData(fileId, fields);
            // 术语定义可能有多条记录，使用exportListTableData
            exportListTableData(document, dataList, fields, exportType);
        } catch (Exception e) {
            // 处理查询失败情况，跳过该部分数据
            XWPFParagraph errorParagraph = document.createParagraph();
            XWPFRun errorRun = errorParagraph.createRun();
            errorRun.setText("查询失败，跳过该部分数据");
            errorRun.setFontSize(12);
            errorRun.setFontFamily("宋体");
            // 记录日志
            e.printStackTrace();
        }
    }

    /**
     * 导出检验要求
     */
    private void exportInspectionRequirement(XWPFDocument document, Long fileId, List<String> fields, String exportType) {
        XWPFParagraph paragraph = document.createParagraph();
        XWPFRun run = paragraph.createRun();
        run.setText("四、检验要求");
        run.setFontSize(14);
        run.setBold(true);
        run.setFontFamily("微软雅黑");

        try {
            List<Map<String, Object>> dataList = wordExportMapper.getInspectionRequirementData(fileId, fields);
            exportListTableData(document, dataList, fields, exportType);
        } catch (Exception e) {
            // 处理查询失败情况，跳过该部分数据
            XWPFParagraph errorParagraph = document.createParagraph();
            XWPFRun errorRun = errorParagraph.createRun();
            errorRun.setText("查询失败，跳过该部分数据");
            errorRun.setFontSize(12);
            errorRun.setFontFamily("宋体");
            // 记录日志
            e.printStackTrace();
        }
    }

    /**
     * 导出其他要求
     */
    private void exportOtherRequirement(XWPFDocument document, Long fileId, List<String> fields, String exportType) {
        XWPFParagraph paragraph = document.createParagraph();
        XWPFRun run = paragraph.createRun();
        run.setText("五、其他要求");
        run.setFontSize(14);
        run.setBold(true);
        run.setFontFamily("微软雅黑");

        try {
            List<Map<String, Object>> dataList = wordExportMapper.getOtherRequirementData(fileId, fields);
            exportListTableData(document, dataList, fields, exportType);
        } catch (Exception e) {
            // 处理查询失败情况，跳过该部分数据
            XWPFParagraph errorParagraph = document.createParagraph();
            XWPFRun errorRun = errorParagraph.createRun();
            errorRun.setText("查询失败，跳过该部分数据");
            errorRun.setFontSize(12);
            errorRun.setFontFamily("宋体");
            // 记录日志
            e.printStackTrace();
        }
    }

    /**
     * 导出附录
     */
    private void exportAppendix(XWPFDocument document, Long fileId, List<String> fields, String exportType) {
        XWPFParagraph paragraph = document.createParagraph();
        XWPFRun run = paragraph.createRun();
        run.setText("六、附录");
        run.setFontSize(14);
        run.setBold(true);
        run.setFontFamily("微软雅黑");

        try {
            List<Map<String, Object>> dataList = wordExportMapper.getAppendixData(fileId, fields);
            exportListTableData(document, dataList, fields, exportType);
        } catch (Exception e) {
            // 处理查询失败情况，跳过该部分数据
            XWPFParagraph errorParagraph = document.createParagraph();
            XWPFRun errorRun = errorParagraph.createRun();
            errorRun.setText("查询失败，跳过该部分数据");
            errorRun.setFontSize(12);
            errorRun.setFontFamily("宋体");
            // 记录日志
            e.printStackTrace();
        }
    }

    /**
     * 导出单条数据到表格
     */
    private void exportTableData(XWPFDocument document, Map<String, Object> data, List<String> fields, String exportType) {
        if (data == null || data.isEmpty()) {
            XWPFParagraph paragraph = document.createParagraph();
            XWPFRun run = paragraph.createRun();
            run.setText("无数据");
            run.setFontSize(12);
            run.setFontFamily("宋体");
            return;
        }

        // 创建表格
        Set<String> keys = exportType.equals("full") ? data.keySet() :
                (fields != null ? fields.stream().collect(Collectors.toSet()) : data.keySet());

        XWPFTable table = document.createTable(1, 2);
        table.setWidth("100%");

        // 设置表头
        XWPFTableRow headerRow = table.getRow(0);
        headerRow.getCell(0).setText("字段名");
        headerRow.getCell(1).setText("字段值");

        // 填充数据
        for (String key : keys) {
            if ("file_id".equals(key) || "id".equals(key)) {
                continue; // 跳过ID字段
            }
            Object value = data.get(key);
            if (value != null) {
                XWPFTableRow dataRow = table.createRow();
                dataRow.getCell(0).setText(formatFieldName(key));
                dataRow.getCell(1).setText(value.toString());
            }
        }

        // 添加空行
        document.createParagraph();
    }

    /**
     * 导出多条数据到表格
     */
    private void exportListTableData(XWPFDocument document, List<Map<String, Object>> dataList, List<String> fields, String exportType) {
        if (dataList == null || dataList.isEmpty()) {
            XWPFParagraph paragraph = document.createParagraph();
            XWPFRun run = paragraph.createRun();
            run.setText("无数据");
            run.setFontSize(12);
            run.setFontFamily("宋体");
            return;
        }

        // 获取所有字段名
        Set<String> keys = new HashSet<>();
        if (exportType.equals("full")) {
            dataList.forEach(map -> keys.addAll(map.keySet()));
        } else if (fields != null) {
            keys.addAll(fields);
        } else {
            keys.addAll(dataList.get(0).keySet());
        }

        // 过滤掉不需要的字段
        keys.remove("file_id");
        keys.remove("id");

        if (keys.isEmpty()) {
            return;
        }

        // 创建表格
        XWPFTable table = document.createTable(1, keys.size());
        table.setWidth("100%");

        // 设置表头
        XWPFTableRow headerRow = table.getRow(0);
        int cellIndex = 0;
        for (String key : keys) {
            headerRow.getCell(cellIndex++).setText(formatFieldName(key));
        }

        // 填充数据
        for (Map<String, Object> data : dataList) {
            XWPFTableRow dataRow = table.createRow();
            cellIndex = 0;
            for (String key : keys) {
                Object value = data.get(key);
                dataRow.getCell(cellIndex++).setText(value != null ? value.toString() : "");
            }
        }

        // 添加空行
        document.createParagraph();
    }

    /**
     * 格式化字段名
     */
    private String formatFieldName(String fieldName) {
        // 简单的字段名格式化，可以根据实际需求扩展
        if (fieldName == null || fieldName.isEmpty()) {
            return fieldName;
        }

        // 替换下划线后的字母为大写（驼峰命名转空格分隔）
        StringBuilder formatted = new StringBuilder();
        formatted.append(Character.toUpperCase(fieldName.charAt(0)));

        for (int i = 1; i < fieldName.length(); i++) {
            char current = fieldName.charAt(i);
            if (current == '_') {
                // 处理下划线
                formatted.append(' ');
            } else if (fieldName.charAt(i - 1) == '_') {
                // 下划线后的字母转为大写
                formatted.append(Character.toUpperCase(current));
            } else {
                formatted.append(current);
            }
        }

        return formatted.toString();
    }
}