package com.example.medical.listener;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.read.listener.ReadListener;
import com.alibaba.excel.util.ListUtils;
import com.example.medical.entity.ExcelInspectionRequirement;
import com.example.medical.mapper.ExcelInspectionRequirementMapper;
import lombok.extern.slf4j.Slf4j;
import java.util.List;

@Slf4j
public class InspectionRequirementListener implements ReadListener<ExcelInspectionRequirement> {

    private static final int BATCH_COUNT = 100;
    private List<ExcelInspectionRequirement> cachedDataList = ListUtils.newArrayListWithExpectedSize(BATCH_COUNT);

    private final ExcelInspectionRequirementMapper mapper;
    private final Long fileId;
    private int rowIndex = 0;

    public InspectionRequirementListener(ExcelInspectionRequirementMapper mapper, Long fileId) {
        this.mapper = mapper;
        this.fileId = fileId;
    }

    @Override
    public void invoke(ExcelInspectionRequirement data, AnalysisContext context) {
        rowIndex++;

        // 调试日志：打印每一行的原始数据
        log.debug("解析到第 {} 行数据 - 项目编号: {}, 项目名称: {}, 项目要求: {}",
                rowIndex,
                data.getProjectNo(),
                data.getProjectName(),
                data.getProjectRequirement());

        // 修改：不再跳过空行，而是处理所有行，但标记空行
        boolean isEmptyRow = true;

        // 检查行是否为空：三个字段都为空
        if (data.getProjectNo() != null && !data.getProjectNo().trim().isEmpty()) {
            isEmptyRow = false;
        } else if (data.getProjectName() != null && !data.getProjectName().trim().isEmpty()) {
            isEmptyRow = false;
        } else if (data.getProjectRequirement() != null && !data.getProjectRequirement().trim().isEmpty()) {
            isEmptyRow = false;
        }

        // 如果是完全空白的行，跳过
        if (isEmptyRow) {
            log.debug("跳过第 {} 行：完全空白的行", rowIndex);
            return;
        }

        // 对于 projectRequirement 为空的合法行，也需要处理
        // 比如 "5 物理要求" 这行，projectNo="5", projectName="物理要求", projectRequirement=""

        log.debug("处理第 {} 条检验要求数据: {}", rowIndex,
                data.getProjectNo() != null ? data.getProjectNo() : "无项目编号");

        // 设置文件ID和提取相关信息
        data.setFileId(fileId);
        data.extractClauseType();        // 提取条款类型
        data.extractParentProjectNo();   // 提取父项目编号
        data.setSortOrder(rowIndex);

        // 确保字符串字段不为null
        if (data.getProjectNo() == null) {
            data.setProjectNo("");
        }
        if (data.getProjectName() == null) {
            data.setProjectName("");
        }
        if (data.getProjectRequirement() == null) {
            data.setProjectRequirement("");
        }

        if (data.getClauseType() == null) {
            data.setClauseType("");
        }
        if (data.getParentProjectNo() == null) {
            data.setParentProjectNo("");
        }

        cachedDataList.add(data);

        if (cachedDataList.size() >= BATCH_COUNT) {
            saveData();
            cachedDataList = ListUtils.newArrayListWithExpectedSize(BATCH_COUNT);
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        saveData();
        log.info("检验要求数据解析完成，共处理 {} 条数据", rowIndex);
    }

    private void saveData() {
        if (!cachedDataList.isEmpty()) {
            try {
                // 调试：打印要保存的数据
                log.debug("准备批量保存 {} 条数据", cachedDataList.size());
                for (int i = 0; i < Math.min(3, cachedDataList.size()); i++) {
                    ExcelInspectionRequirement item = cachedDataList.get(i);
                    log.debug("第{}条: 编号={}, 名称={}, 要求={}",
                            i+1, item.getProjectNo(), item.getProjectName(), item.getProjectRequirement());
                }

                mapper.batchInsert(cachedDataList);
                log.info("批量保存检验要求，共 {} 条", cachedDataList.size());
            } catch (Exception e) {
                log.error("批量保存检验要求失败", e);
                // 如果批量插入失败，尝试单条插入
                for (ExcelInspectionRequirement data : cachedDataList) {
                    try {
                        mapper.insert(data);
                    } catch (Exception ex) {
                        log.error("保存单条检验要求失败: {}", data.getProjectNo(), ex);
                    }
                }
            }
        }
    }
}