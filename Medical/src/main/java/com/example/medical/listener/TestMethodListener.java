package com.example.medical.listener;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.read.listener.ReadListener;
import com.example.medical.entity.ExcelTestMethod;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
public class TestMethodListener implements ReadListener<Map<Integer, String>> {

    private final List<ExcelTestMethod> testMethods = new ArrayList<>();
    private final Long fileId;
    private final String sheetName;
    private int totalRows = 0;
    private int validRows = 0;

    // Excel列索引常量
    private static final int COL_PROJECT_NO = 0;    // A列：项目编号
    private static final int COL_PROJECT_NAME = 1;  // B列：项目名称
    private static final int COL_TEST_METHOD = 2;   // C列：试验方法

    public TestMethodListener(Long fileId, String sheetName) {
        this.fileId = fileId;
        this.sheetName = sheetName;
    }

    @Override
    public void invoke(Map<Integer, String> data, AnalysisContext context) {
        totalRows++;

        // 获取各列数据
        String projectNo = data.get(COL_PROJECT_NO);
        String projectName = data.get(COL_PROJECT_NAME);
        String testMethod = data.get(COL_TEST_METHOD);

        // 跳过表头（如果第一行是标题）
        int rowIndex = context.readRowHolder().getRowIndex();
        if (rowIndex == 0) {
            // 检查是否是表头
            boolean isHeader = false;
            if (projectNo != null && projectNo.contains("项目编号")) {
                isHeader = true;
            }
            if (projectName != null && projectName.contains("项目名称")) {
                isHeader = true;
            }
            if (testMethod != null && testMethod.contains("试验方法")) {
                isHeader = true;
            }

            if (isHeader) {
                log.debug("跳过表头行: 行号={}, A={}, B={}, C={}",
                        rowIndex, projectNo, projectName, testMethod);
                return;
            }
        }

        // 检查数据有效性
        boolean isValid = false;
        boolean hasProjectInfo = false;
        if (projectNo != null && !projectNo.trim().isEmpty()) {
            hasProjectInfo = true;
        }
        if (projectName != null && !projectName.trim().isEmpty()) {
            hasProjectInfo = true;
        }
        if (hasProjectInfo) {
            isValid = true;
        }

        if (isValid) {
            ExcelTestMethod entity = new ExcelTestMethod();
            entity.setFileId(fileId);
            entity.setProjectNo(projectNo != null ? projectNo.trim() : "");
            entity.setProjectName(projectName != null ? projectName.trim() : "");
            entity.setTestMethod(testMethod != null ? testMethod.trim() : "");

            testMethods.add(entity);
            validRows++;

            // 调试日志
            if (validRows <= 5) {
                log.debug("解析到试验方法数据[{}]: 编号={}, 名称={}, 方法长度={}",
                        rowIndex,
                        entity.getProjectNo(),
                        entity.getProjectName(),
                        entity.getTestMethod().length());
            }
        } else {
            // 记录无效行
            log.debug("跳过无效行[{}]: 编号={}, 名称={}, 方法={}",
                    rowIndex,
                    projectNo,
                    projectName,
                    testMethod != null ? "长度" + testMethod.length() : "null");
        }

        // 每100条处理一次，避免内存溢出
        if (testMethods.size() >= 100) {
            log.info("解析到 {} 条有效数据，待处理", testMethods.size());
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        log.info("{} 数据解析完成，共读取 {} 行，有效数据 {} 条",
                sheetName, totalRows, validRows);

        if (validRows > 0) {
            // 打印前5条数据示例
            int showCount = Math.min(5, testMethods.size());
            for (int i = 0; i < showCount; i++) {
                ExcelTestMethod item = testMethods.get(i);
                String shortMethod = item.getTestMethod().length() > 50
                        ? item.getTestMethod().substring(0, 50) + "..."
                        : item.getTestMethod();
                log.info("示例{}: 编号={}, 名称={}, 方法={}",
                        i + 1, item.getProjectNo(), item.getProjectName(), shortMethod);
            }
        }
    }

    /**
     * 获取解析到的数据
     */
    public List<ExcelTestMethod> getTestMethods() {
        return testMethods;
    }

    /**
     * 获取统计信息
     */
    public int getTotalRows() {
        return totalRows;
    }

    public int getValidRows() {
        return validRows;
    }

    /**
     * 清空数据（复用监听器时使用）
     */
    public void clear() {
        testMethods.clear();
        totalRows = 0;
        validRows = 0;
    }
}