package com.example.medical.service;

import com.example.medical.mapper.ChangeStandardMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
public class ChangeStandardService {

    @Autowired
    private ChangeStandardMapper changeStandardMapper;

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> changeStandard(Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();

        try {
            // 参数校验
            String standardNo = (String) request.get("standard_no");
            Integer appendixId = (Integer) request.get("appendix_id");
            String appendixData = (String) request.get("appendix_data");

            // 校验逻辑
            if (standardNo == null || standardNo.trim().isEmpty()) {
                return createErrorResponse(400, "国际编号不能为空");
            }

            if (appendixId == null) {
                return createErrorResponse(400, "附录ID不能为空");
            }

            if (appendixId < 0 || appendixId > 255) {
                return createErrorResponse(400, "附录ID必须在0-255范围内");
            }

            if (appendixData == null || appendixData.trim().isEmpty()) {
                return createErrorResponse(400, "附录内容不能为空");
            }

            // 检查记录是否存在
            if (!changeStandardMapper.existsByStandardNoAndAppendixId(standardNo, appendixId)) {
                return createErrorResponse(400, "指定的标准附录不存在");
            }

            // 更新附录数据
            int updateResult = changeStandardMapper.updateAppendixData(standardNo, appendixId, appendixData);
            if (updateResult <= 0) {
                return createErrorResponse(500, "修改失败");
            }

            // 返回成功响应
            return createSuccessResponse("修改成功");

        } catch (Exception e) {
            return createErrorResponse(500, "系统异常：" + e.getMessage());
        }
    }

    private Map<String, Object> createSuccessResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", message);
        return response;
    }

    private Map<String, Object> createErrorResponse(int code, String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("code", code);
        response.put("message", message);
        return response;
    }
}