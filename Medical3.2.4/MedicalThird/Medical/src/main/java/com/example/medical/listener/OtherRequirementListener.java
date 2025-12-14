package com.example.medical.listener;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.example.medical.entity.ExcelOtherRequirement;
import com.example.medical.mapper.ExcelOtherRequirementMapper;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 其他要求数据导入监听器
 */
@Slf4j
public class OtherRequirementListener extends AnalysisEventListener<ExcelOtherRequirement> {

    private static final int BATCH_SIZE = 50;
    private final List<ExcelOtherRequirement> cachedData = new ArrayList<>();
    private final ExcelOtherRequirementMapper mapper;
    private final Long fileId;
    private int rowIndex = 0;

    public OtherRequirementListener(ExcelOtherRequirementMapper mapper, Long fileId) {
        this.mapper = mapper;
        this.fileId = fileId;
    }

    @Override
    public void invoke(ExcelOtherRequirement data, AnalysisContext context) {
        rowIndex++;

        // 跳过表头行
        if (rowIndex == 1 && "项目编号".equals(data.getProjectNo())) {
            log.info("跳过表头行");
            return;
        }

        // 设置基本属性
        data.setFileId(fileId);
        data.setSortOrder(rowIndex);
        data.setCreateTime(new Date());

        // 设置要求类型
        setRequirementType(data);

        // 验证必要数据
        if (data.getProjectNo() == null || data.getProjectNo().trim().isEmpty()) {
            log.warn("跳过空数据行: {}", rowIndex);
            return;
        }

        // 清理数据
        data.setProjectNo(data.getProjectNo().trim());
        if (data.getProjectName() != null) {
            data.setProjectName(data.getProjectName().trim());
        }
        if (data.getProjectRequirement() != null) {
            data.setProjectRequirement(data.getProjectRequirement().trim());
        }

        cachedData.add(data);

        // 批量保存
        if (cachedData.size() >= BATCH_SIZE) {
            saveBatch();
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        // 保存剩余数据
        if (!cachedData.isEmpty()) {
            saveBatch();
        }
        log.info("其他要求导入完成，共 {} 条数据", cachedData.size());
    }

    private void setRequirementType(ExcelOtherRequirement data) {
        if (data.getProjectNo() == null) {
            data.setRequirementType("其他");
            return;
        }

        String projectNo = data.getProjectNo().trim();
        if (projectNo.startsWith("8")) {
            data.setRequirementType("包装");
        } else if (projectNo.startsWith("9")) {
            data.setRequirementType("标志");
        } else if (projectNo.startsWith("10")) {
            data.setRequirementType("贮存");
        } else {
            data.setRequirementType("其他");
        }
    }

    private void saveBatch() {
        try {
            mapper.batchInsert(cachedData);
            log.debug("批量保存 {} 条其他要求数据", cachedData.size());
        } catch (Exception e) {
            log.error("批量保存失败，转为逐条保存", e);
            // 逐条保存
            for (ExcelOtherRequirement data : cachedData) {
                try {
                    mapper.insert(data);
                } catch (Exception ex) {
                    log.error("保存数据失败: {}-{}",
                            data.getProjectNo(), data.getProjectName());
                }
            }
        } finally {
            cachedData.clear();
        }
    }
}