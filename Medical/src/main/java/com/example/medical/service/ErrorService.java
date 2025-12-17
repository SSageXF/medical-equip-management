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

    /**
     * 根据错误ID删除错误记录
     * @param errorId 错误ID
     * @return 受影响的行数（>0=删除成功，0=未找到）
     */
    public int deleteErrorById(Integer errorId) {
        if (errorId == null) {
            return 0;
        }
        return errorMapper.deleteErrorById(errorId);
    }

    /**
     * 提交错误：将错误状态从0（待处理）更新为1（已提交）
     * @param errorId 错误ID
     * @return 受影响的行数（>0=提交成功，0=未找到或状态不是0）
     */
    public int submitError(Integer errorId) {
        if (errorId == null) {
            return 0;
        }
        return errorMapper.submitError(errorId);
    }

    /**
     * 新增错误记录
     * @param standardNo 国标编号
     * @param standardName 国标名称
     * @param errorInfo 报错信息
     * @return 受影响的行数（>0=新增成功，0=新增失败）
     */
    public int addError(String standardNo, String standardName, String errorInfo) {
        if (standardNo == null || standardNo.trim().isEmpty()) {
            return 0;
        }
        if (standardName == null || standardName.trim().isEmpty()) {
            return 0;
        }
        if (errorInfo == null || errorInfo.trim().isEmpty()) {
            return 0;
        }

        // 兼容：标准编号可能包含不同的空格/破折号写法，导致与 std_standard 不一致从而触发外键失败。
        // 这里先解析出 std_standard 中真实存在的 standard_no，再用于插入 biz_error_basic。
        String canonical = errorMapper.resolveCanonicalStandardNo(standardNo);
        if (canonical == null || canonical.trim().isEmpty()) {
            // -2 表示“标准编号在 std_standard 中不存在”（用于 Controller 返回 400）
            return -2;
        }

        return errorMapper.insertError(canonical, standardName, errorInfo);
    }
}

