package com.example.medical.listener;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.metadata.data.ReadCellData;
import com.example.medical.entity.ExcelAppendix;
import com.example.medical.mapper.ExcelAppendixMapper;
import lombok.extern.slf4j.Slf4j;

import java.util.Date;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
public class AppendixListener extends AnalysisEventListener<Map<Integer, String>> {

    private final ExcelAppendixMapper mapper;
    private final Long fileId;
    private final String sheetName;
    private String appendixCode = "";
    private String fullContent = "";
    private boolean hasReadFirstRow = false;

    // 正则匹配附录代码
    private static final Pattern APPENDIX_CODE_PATTERN = Pattern.compile("附\\s*录\\s*([A-H])");
    private static final Pattern APPENDIX_TYPE_PATTERN = Pattern.compile("\\((资料性附录|规范性附录)\\)");

    public AppendixListener(ExcelAppendixMapper mapper, Long fileId, String sheetName) {
        this.mapper = mapper;
        this.fileId = fileId;
        this.sheetName = sheetName;
        this.appendixCode = extractAppendixCodeFromSheetName(sheetName);
        log.info("附录[{}] 开始导入，代码: {}", sheetName, appendixCode);
    }

    @Override
    public void invoke(Map<Integer, String> rowData, AnalysisContext context) {
        // 只读取第一行（A1单元格）
        if (!hasReadFirstRow) {
            hasReadFirstRow = true;

            // 获取A列（索引0）的内容
            String cellA = rowData.get(0);

            if (cellA != null && !cellA.trim().isEmpty()) {
                fullContent = cellA.trim();

                // 从内容中提取附录代码
                extractAppendixInfo(fullContent);

                log.info("附录[{}] A1单元格内容长度: {} 字符", sheetName, fullContent.length());

                // 打印前100个字符用于调试
                if (fullContent.length() > 100) {
                    log.debug("内容预览: {}...", fullContent.substring(0, 100));
                } else {
                    log.debug("内容: {}", fullContent);
                }
            } else {
                log.warn("附录[{}] A1单元格内容为空", sheetName);
            }
        } else {
            // 如果还有后续行，说明不是我们预期的格式，记录日志但忽略
            log.debug("附录[{}] 有第{}行数据，但只读取A1单元格", sheetName, context.readRowHolder().getRowIndex() + 1);
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        if (fullContent.isEmpty()) {
            log.warn("附录[{}] 没有读取到内容", sheetName);
            return;
        }

        try {
            // 删除旧数据
            mapper.deleteByFileIdAndCode(fileId, appendixCode);

            // 创建附录实体
            ExcelAppendix appendix = new ExcelAppendix();
            appendix.setFileId(fileId);
            appendix.setAppendixCode(appendixCode);
            appendix.setAppendixName(sheetName);
            appendix.setAppendixTitle(extractAppendixTitle(fullContent));
            appendix.setAppendixContent(fullContent);
            appendix.setAppendixType(determineAppendixType(fullContent));
            appendix.setSortOrder(getAppendixOrder(appendixCode));
            appendix.setCreateTime(new Date());

            // 保存到数据库
            int result = mapper.insert(appendix);

            if (result > 0) {
                log.info("导入附录成功: {} (代码: {}), 内容长度: {} 字符",
                        sheetName, appendixCode, fullContent.length());
            } else {
                log.error("导入附录失败: {}", sheetName);
            }

        } catch (Exception e) {
            log.error("保存附录失败: {}", sheetName, e);
        }
    }

    @Override
    public void invokeHead(Map<Integer, ReadCellData<?>> headMap, AnalysisContext context) {
        log.debug("附录[{}] 表头，列数: {}", sheetName, headMap.size());
    }

    // ========== 辅助方法 ==========

    private String extractAppendixCodeFromSheetName(String sheetName) {
        // 从Sheet名称提取附录代码：如"附录A" -> "A"
        if (sheetName.contains("附录")) {
            String code = sheetName.replace("附录", "").trim();
            if (code.length() > 0 && code.matches("[A-H]")) {
                return code;
            }
        }
        return "A"; // 默认值
    }

    private void extractAppendixInfo(String firstLine) {
        // 从第一行内容提取附录代码
        Matcher codeMatcher = APPENDIX_CODE_PATTERN.matcher(firstLine);
        if (codeMatcher.find()) {
            String code = codeMatcher.group(1);
            if (code != null && !code.isEmpty()) {
                this.appendixCode = code;
                log.debug("从内容提取到附录代码: {}", code);
            }
        }
    }

    private String extractAppendixTitle(String content) {
        String[] lines = content.split("\n");

        // 查找可能的标题行
        for (String line : lines) {
            line = line.trim();
            if (line.length() > 10 && !line.startsWith("附 录")) {
                // 包含关键字的行很可能是标题
                if (line.contains("本标准") ||
                        line.contains("试验方法") ||
                        line.contains("容量允差") ||
                        line.contains("滑动性能")) {
                    return line;
                }
            }
        }

        // 返回第一行有意义的行
        for (String line : lines) {
            line = line.trim();
            if (line.length() > 5 && !line.startsWith("附 录")) {
                return line;
            }
        }

        return sheetName; // 默认返回Sheet名称
    }

    private String determineAppendixType(String content) {
        Matcher typeMatcher = APPENDIX_TYPE_PATTERN.matcher(content);
        if (typeMatcher.find()) {
            String type = typeMatcher.group(1);
            if (type.contains("资料性")) {
                return "informative";
            } else if (type.contains("规范性")) {
                return "normative";
            }
        }
        return "normative"; // 默认规范性
    }

    private int getAppendixOrder(String code) {
        if (code != null && code.length() > 0) {
            char c = code.charAt(0);
            if (c >= 'A' && c <= 'H') {
                return c - 'A' + 1;
            }
        }
        return 1;
    }
}