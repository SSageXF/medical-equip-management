package com.example.medical.service;

import com.example.medical.mapper.ErrorMapper;
import com.example.medical.mapper.ExcelFileRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

@Service
public class ErrorService {

    @Autowired
    private ErrorMapper errorMapper;

    @Autowired
    private ExcelFileRecordMapper excelFileRecordMapper;

    public List<Map<String, Object>> getAllErrors() {
        return errorMapper.selectAll();
    }

    public int updateAppendixData(String standardNo, Integer appendixId, String appendixData) {
        return errorMapper.updateAppendixData(standardNo, appendixId, appendixData);
    }

    /**
     * 根据主表ID删除该文件及其所有关联子表数据
     * 利用外键 ON DELETE CASCADE，实际只需要删除父表记录
     *
     * @param fileId excel_file_record 表的主键ID
     * @return 受影响的行数（1=删除成功，0=未找到）
     */
    public int deleteFileAndRelatedRecords(Long fileId) {
        if (fileId == null) {
            return 0;
        }
        return excelFileRecordMapper.deleteById(fileId);
    }
}

