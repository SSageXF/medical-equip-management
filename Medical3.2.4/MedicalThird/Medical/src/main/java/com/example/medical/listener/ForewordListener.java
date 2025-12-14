package com.example.medical.listener;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.read.listener.ReadListener;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

@Slf4j
public class ForewordListener implements ReadListener<Map<Integer, String>> {

    private final Map<String, StringBuilder> contentMap = new HashMap<>();
    private String currentSection = null;
    private final String sheetName;

    // 预定义的章节标题
    private static final String[] SECTION_TITLES = {
            "前言", "引言", "范围", "规范性引用文件", "命名"
    };

    public ForewordListener(String sheetName) {
        this.sheetName = sheetName;
        // 初始化内容构建器
        for (String title : SECTION_TITLES) {
            contentMap.put(title, new StringBuilder());
        }
    }

    @Override
    public void invoke(Map<Integer, String> data, AnalysisContext context) {
        int rowIndex = context.readRowHolder().getRowIndex();

        // 获取A列（字段名）和B列（内容）
        String fieldName = data.get(0);  // A列
        String fieldValue = data.get(1); // B列

        // 调试日志
        log.debug("第{}行: A列='{}', B列长度={}",
                rowIndex,
                fieldName != null ? fieldName : "null",
                fieldValue != null ? fieldValue.length() : 0);

        if (fieldName != null && !fieldName.trim().isEmpty()) {
            String trimmedField = fieldName.trim();

            // 检查是否是章节标题
            if (isSectionTitle(trimmedField)) {
                currentSection = trimmedField;
                log.debug("检测到章节标题: {}", currentSection);

                // 如果B列有内容，添加到对应章节
                if (fieldValue != null && !fieldValue.trim().isEmpty()) {
                    contentMap.get(currentSection).append(fieldValue.trim()).append("\n");
                }
            }
            // 如果不是章节标题，但有内容，且当前有活动章节
            else if (fieldValue != null && !fieldValue.trim().isEmpty() && currentSection != null) {
                // 追加到当前章节
                String trimmedValue = fieldValue.trim();
                contentMap.get(currentSection).append(trimmedValue).append("\n");
                log.debug("将内容追加到章节[{}], 追加长度: {}", currentSection, trimmedValue.length());
            }
        }
        // 如果没有字段名，但有内容，且当前有活动章节，也追加内容
        else if (fieldValue != null && !fieldValue.trim().isEmpty() && currentSection != null) {
            String trimmedValue = fieldValue.trim();
            contentMap.get(currentSection).append(trimmedValue).append("\n");
            log.debug("无字段名行追加到章节[{}], 长度: {}", currentSection, trimmedValue.length());
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        log.info("{} 数据解析完成", sheetName);

        // 统计和输出结果
        int totalSections = 0;
        int totalContentLength = 0;

        for (Map.Entry<String, StringBuilder> entry : contentMap.entrySet()) {
            String content = entry.getValue().toString().trim();
            if (!content.isEmpty()) {
                totalSections++;
                totalContentLength += content.length();

                log.info("章节[{}]: {} 字符", entry.getKey(), content.length());
                if (content.length() > 100) {
                    log.debug("内容预览: {}...", content.substring(0, Math.min(100, content.length())));
                } else if (content.length() > 0) {
                    log.debug("内容: {}", content);
                }
            }
        }

        log.info("总共解析了 {} 个章节，总内容长度: {} 字符", totalSections, totalContentLength);
    }

    /**
     * 判断是否是预定义的章节标题
     */
    private boolean isSectionTitle(String text) {
        if (text == null) return false;

        for (String title : SECTION_TITLES) {
            if (title.equals(text.trim())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 获取指定章节的内容
     */
    public String getContentByKey(String key) {
        StringBuilder builder = contentMap.get(key);
        if (builder != null) {
            String content = builder.toString().trim();
            // 如果内容太长，截断到数据库字段允许的长度
            if (content.length() > 65535) {
                log.warn("章节[{}] 内容过长，截断到65535字符", key);
                return content.substring(0, 65535);
            }
            return content;
        }
        return "";
    }

    /**
     * 获取所有内容（Map形式）
     */
    public Map<String, String> getContentMap() {
        Map<String, String> result = new HashMap<>();
        for (Map.Entry<String, StringBuilder> entry : contentMap.entrySet()) {
            String content = entry.getValue().toString().trim();
            if (!content.isEmpty()) {
                result.put(entry.getKey(), content);
            }
        }
        return result;
    }
}