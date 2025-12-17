package com.example.medical.service;

import com.example.medical.mapper.StandardMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class StandardService {

    @Autowired
    private StandardMapper standardMapper;

    /**
     * 验证标准编号格式
     */
    public boolean validateStandardNoFormat(String standardNo) {
        // 允许更宽松的格式：
        // - 代号可包含 /（如 GB/T、YY/T）
        // - 允许有无空格
        // - 允许多种横杠字符（- — – － 等）
        // 例如：GB 15810-2019, YY0469-2023, YY/T 1906—2023
        if (standardNo == null || standardNo.trim().isEmpty()) {
            return false;
        }

        String s = standardNo.trim();
        // 代号(含/可选) + 可选空格 + 编号 + 横杠(多种) + 年代号
        // 注意：这里仅做格式兜底校验，实际是否存在由数据库查询决定
        return s.matches("^[A-Za-z0-9/]+\\s*[A-Za-z0-9]+[-—–－\\u2212\\uFE63\\uFF0D]\\s*[0-9]{4}$");
    }

    /**
     * 根据标准编号检索标准
     */
    public Map<String, Object> searchStandard(String standardNo) {
        return standardMapper.selectByStandardNo(standardNo);
    }

    /**
     * 检查标准是否存在
     */
    public boolean standardExists(String standardNo) {
        return standardMapper.existsByStandardNo(standardNo) > 0;
    }
}