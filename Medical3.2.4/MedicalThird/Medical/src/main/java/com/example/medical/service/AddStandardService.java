package com.example.medical.service;

import com.example.medical.mapper.AddStandardMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AddStandardService {

    @Autowired
    private AddStandardMapper addStandardMapper;

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> addStandard(Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();

        try {
            // 参数校验
            String standardNo = (String) request.get("standard_no");
            String standardName = (String) request.get("standard_name");
            List<Map<String, Object>> appendices = (List<Map<String, Object>>) request.get("appendices");

            // 校验逻辑
            if (standardNo == null || standardNo.trim().isEmpty()) {
                return createErrorResponse(400, "国际编号不能为空");
            }

            if (standardName == null || standardName.trim().isEmpty()) {
                return createErrorResponse(400, "国际名称不能为空");
            }

            // 检查标准编号是否已存在
            if (addStandardMapper.existsByStandardNo(standardNo)) {
                return createErrorResponse(400, "该国际编号已存在");
            }

            // 验证附录数据
            int appendixCount = validateAppendices(appendices);
            if (appendixCount == -1) {
                return createErrorResponse(400, "附录数据校验失败");
            }

            // 插入主表数据
            Map<String, Object> standardMap = new HashMap<>();
            standardMap.put("standard_no", standardNo);
            standardMap.put("standard_name", standardName);
            standardMap.put("input_time", new Date());
            standardMap.put("appendix_count", appendixCount);  // 修正字段名

            int mainResult = addStandardMapper.insertStandard(standardMap);
            if (mainResult <= 0) {
                return createErrorResponse(500, "标准主表插入失败");
            }

            // 插入附录数据
            if (appendixCount > 0) {
                boolean detailSuccess = insertStandardDetails(standardNo, appendices);
                if (!detailSuccess) {
                    throw new RuntimeException("附录数据插入失败");
                }
            }

            // 返回成功响应
            return createSuccessResponse("标准新增成功");

        } catch (Exception e) {
            return createErrorResponse(500, "系统异常：" + e.getMessage());
        }
    }

    /**
     * 验证附录数据
     */
    private int validateAppendices(List<Map<String, Object>> appendices) {
        if (appendices == null || appendices.isEmpty()) {
            return 0;
        }

        for (Map<String, Object> appendix : appendices) {
            Integer appendixId = (Integer) appendix.get("appendix_id");  // 修正字段名
            String appendixData = (String) appendix.get("appendix_data");  // 修正字段名

            if (appendixId == null || appendixId < 0 || appendixId > 255) {
                return -1;
            }

            if (appendixData == null || appendixData.trim().isEmpty()) {
                return -1;
            }
        }
        return appendices.size();
    }

    /**
     * 插入标准详情数据
     */
    private boolean insertStandardDetails(String standardNo, List<Map<String, Object>> appendices) {
        for (Map<String, Object> appendix : appendices) {
            Map<String, Object> detailMap = new HashMap<>();
            detailMap.put("standard_no", standardNo);
            detailMap.put("appendix_id", appendix.get("appendix_id"));  // 修正字段名
            detailMap.put("appendix_data", appendix.get("appendix_data"));  // 修正字段名

            int result = addStandardMapper.insertStandardDetail(detailMap);
            if (result <= 0) {
                return false;
            }
        }
        return true;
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