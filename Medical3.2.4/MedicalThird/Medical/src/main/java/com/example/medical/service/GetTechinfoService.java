package com.example.medical.service;

import com.example.medical.mapper.GetTechinfoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class GetTechinfoService {

    @Autowired
    private GetTechinfoMapper getTechinfoMapper;

    /**
     * 根据标准号获取技术信息
     * @param standardNo 标准号
     * @return 包含标准信息和术语定义的Map
     */
    public Map<String, Object> getTechinfoByStandardNo(String standardNo) {
        // 参数校验
        if (standardNo == null || standardNo.trim().isEmpty()) {
            throw new IllegalArgumentException("标准号不能为空");
        }

        // 构建响应结果
        Map<String, Object> result = new HashMap<>();

        // 查询标准基本信息
        Map<String, Object> standardInfo = getTechinfoMapper.selectStandardInfoByStandardNo(standardNo);

        if (standardInfo != null && !standardInfo.isEmpty()) {
            // 查询file_id
            Long fileId = getTechinfoMapper.selectFileIdByStandardNo(standardNo);

            // 查询术语和定义
            List<Map<String, Object>> termDefinitions = getTechinfoMapper.selectTermDefinitionsByFileId(fileId);

            // 构建响应数据
            result.put("code", 200);
            result.put("message", "查询成功");
            result.put("standardInfo", standardInfo);
            result.put("termDefinitions", termDefinitions);
        } else {
            result.put("code", 404);
            result.put("message", "未找到该标准号的信息");
            result.put("standardInfo", null);
            result.put("termDefinitions", null);
        }

        return result;
    }
}