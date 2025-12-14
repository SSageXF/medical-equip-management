package com.example.medical.service;

import com.example.medical.mapper.GetWordListMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class GetWordListService {

    @Autowired
    private GetWordListMapper getWordListMapper;

    /**
     * 根据标准号获取所有表的字段信息
     * @param standardNo 标准号
     * @return 包含所有表字段信息的Map
     */
    public Map<String, Object> getWordListByStandardNo(String standardNo) {
        // 参数校验
        if (standardNo == null || standardNo.trim().isEmpty()) {
            throw new IllegalArgumentException("标准号不能为空");
        }

        // 查询file_id
        Long fileId = getWordListMapper.getWordListGetFileIdByStandardNo(standardNo);
        if (fileId == null) {
            throw new RuntimeException("未找到该标准号对应的文件信息");
        }

        // 获取各表字段信息
        Map<String, Object> result = new HashMap<>();
        result.put("excel_appendix", getWordListExtractFieldNames(getWordListMapper.getWordListGetAppendixColumns()));
        result.put("excel_file_record", getWordListExtractFieldNames(getWordListMapper.getWordListGetFileRecordColumns()));
        result.put("excel_foreword", getWordListExtractFieldNames(getWordListMapper.getWordListGetForewordColumns()));
        result.put("excel_inspection_requirement", getWordListExtractFieldNames(getWordListMapper.getWordListGetInspectionRequirementColumns()));
        result.put("excel_other_requirement", getWordListExtractFieldNames(getWordListMapper.getWordListGetOtherRequirementColumns()));
        result.put("excel_standard_info", getWordListExtractFieldNames(getWordListMapper.getWordListGetStandardInfoColumns()));
        result.put("excel_term_definition", getWordListExtractFieldNames(getWordListMapper.getWordListGetTermDefinitionColumns()));

        // 包含file_id信息
        result.put("file_id", fileId);
        result.put("standard_no", standardNo);

        return result;
    }

    /**
     * 从数据库返回的字段信息中提取字段名
     * @param columnsResult 数据库返回的字段信息列表
     * @return 字段名列表
     */
    private List<String> getWordListExtractFieldNames(List<Map<String, Object>> columnsResult) {
        List<String> fieldNames = new ArrayList<>();
        if (columnsResult != null) {
            for (Map<String, Object> column : columnsResult) {
                // MySQL中字段名为'Field'，其他数据库可能不同
                Object fieldName = column.get("Field");
                if (fieldName != null) {
                    fieldNames.add(fieldName.toString());
                }
            }
        }
        return fieldNames;
    }
}