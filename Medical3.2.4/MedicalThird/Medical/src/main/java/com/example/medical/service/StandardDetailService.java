package com.example.medical.service;

import com.example.medical.mapper.StandardDetailMapper;
import com.example.medical.mapper.StandardMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class StandardDetailService {

    @Autowired
    private StandardDetailMapper standardMapper;

    /**
     * 验证标准编号格式
     */
    public boolean validateStandardNoFormat(String standardNo) {
        // 格式：标准代号 + 空格 + 编号 + - + 年代号
        // 例如：GB 15810-2019, YY0469-2023
        if (standardNo == null || standardNo.trim().isEmpty()) {
            return false;
        }

        // 简单格式验证：包含空格和横杠
        return standardNo.matches("^[A-Za-z0-9]+\\s+[A-Za-z0-9]+-[0-9]{4}$") ||
                standardNo.matches("^[A-Za-z0-9]+-[0-9]{4}$");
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

    /**
     * 根据编号查询国标对应的所有附录
     * */
    public List<Map<String, Object>> searchAppendixData(String standardNo) {
        return standardMapper.selectAppendixDataByStandardNo(standardNo);
    }


}