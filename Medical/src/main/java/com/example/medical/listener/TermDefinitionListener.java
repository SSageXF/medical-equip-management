package com.example.medical.listener;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.read.listener.ReadListener;
import com.alibaba.excel.util.ListUtils;
import com.example.medical.entity.ExcelTermDefinition;
import com.example.medical.mapper.ExcelTermDefinitionMapper;
import lombok.extern.slf4j.Slf4j;
import java.util.List;

@Slf4j
public class TermDefinitionListener implements ReadListener<ExcelTermDefinition> {

    private static final int BATCH_COUNT = 100;
    private List<ExcelTermDefinition> cachedDataList = ListUtils.newArrayListWithExpectedSize(BATCH_COUNT);

    private final ExcelTermDefinitionMapper mapper;
    private final Long fileId;
    private int rowIndex = 0;

    public TermDefinitionListener(ExcelTermDefinitionMapper mapper, Long fileId) {
        this.mapper = mapper;
        this.fileId = fileId;
    }

    @Override
    public void invoke(ExcelTermDefinition data, AnalysisContext context) {
        rowIndex++;
        log.debug("解析到第 {} 条术语定义数据: {}", rowIndex, data.getTermNo());

        // 设置文件ID和排序
        data.setFileId(fileId);
        data.setSortOrder(rowIndex);
        cachedDataList.add(data);

        if (cachedDataList.size() >= BATCH_COUNT) {
            saveData();
            cachedDataList = ListUtils.newArrayListWithExpectedSize(BATCH_COUNT);
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        saveData();
        log.info("术语定义数据解析完成，共处理 {} 条数据", rowIndex);
    }

    private void saveData() {
        if (!cachedDataList.isEmpty()) {
            try {
                mapper.batchInsert(cachedDataList);
                log.info("批量保存术语定义，共 {} 条", cachedDataList.size());
            } catch (Exception e) {
                log.error("批量保存术语定义失败", e);
                // 如果批量插入失败，尝试单条插入
                for (ExcelTermDefinition data : cachedDataList) {
                    try {
                        mapper.insert(data);
                    } catch (Exception ex) {
                        log.error("保存单条术语定义失败: {}", data.getTermNo(), ex);
                    }
                }
            }
        }
    }
}