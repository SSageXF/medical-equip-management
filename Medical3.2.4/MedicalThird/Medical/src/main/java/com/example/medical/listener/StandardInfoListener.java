package com.example.medical.listener;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.read.listener.ReadListener;
import com.example.medical.entity.ExcelStandardInfo;
import com.example.medical.mapper.ExcelStandardInfoMapper;
import lombok.extern.slf4j.Slf4j;
import java.util.*;

@Slf4j
public class StandardInfoListener implements ReadListener<ExcelStandardInfo> {

    private final ExcelStandardInfoMapper mapper;
    private final Long fileId;
    private final Map<String, String> dataMap = new LinkedHashMap<>();
    private int rowIndex = 0;

    public StandardInfoListener(ExcelStandardInfoMapper mapper, Long fileId) {
        this.mapper = mapper;
        this.fileId = fileId;
    }

    @Override
    public void invoke(ExcelStandardInfo rowData, AnalysisContext context) {
        rowIndex++;

        if (rowData != null) {
            String fieldName = rowData.getFieldName();
            String fieldValue = rowData.getFieldValue();

            if (fieldName != null && !fieldName.trim().isEmpty()) {
                fieldName = fieldName.trim();
                fieldValue = fieldValue != null ? fieldValue.trim() : "";

                dataMap.put(fieldName, fieldValue);
                log.debug("第{}行: {} = {}", rowIndex, fieldName, fieldValue);
            }
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        try {
            log.info("标准信息读取完成，共读取 {} 行数据", rowIndex);
            log.info("收集到的数据: {}", dataMap);

            if (!dataMap.isEmpty()) {
                // 创建实体对象
                ExcelStandardInfo standardInfo = new ExcelStandardInfo();
                standardInfo.setFileId(fileId);

                // 从Map中提取数据并设置到对应字段
                standardInfo.setStandardNo(dataMap.get("标准编号"));
                standardInfo.setStandardName(dataMap.get("标准名称"));
                standardInfo.setEnglishName(dataMap.get("英文名称"));
                standardInfo.setIsoStandardRef(dataMap.get("国际标准引用型式"));
                standardInfo.setPublishDate(dataMap.get("发布日期"));
                standardInfo.setImplementDate(dataMap.get("实施日期"));

                // 设置创建时间
                standardInfo.setCreateTime(new java.util.Date());

                // 调试：打印要保存的数据
                log.info("准备保存的标准信息: {}", standardInfo);

                // 保存到数据库
                int result = mapper.insert(standardInfo);

                if (result > 0) {
                    log.info("成功保存标准信息: {}", standardInfo.getStandardNo());
                } else {
                    log.error("保存标准信息失败，插入结果为0");
                }
            } else {
                log.warn("标准信息sheet未读取到数据");
            }

        } catch (Exception e) {
            log.error("保存标准信息失败", e);
            throw new RuntimeException("保存标准信息失败: " + e.getMessage(), e);
        }
    }
}