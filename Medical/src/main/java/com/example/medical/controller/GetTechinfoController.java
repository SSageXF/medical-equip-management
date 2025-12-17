package com.example.medical.controller;

import com.example.medical.service.GetTechinfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class GetTechinfoController {

    @Autowired
    private GetTechinfoService getTechinfoService;

    /**
     * 根据标准号获取技术信息接口
     * @param standardNo 标准号
     * @return 包含标准信息和术语定义的响应
     */
    @GetMapping("/api/getTechinfo")
    public Map<String, Object> getTechinfo(@RequestParam("standard_no") String standardNo) {
        try {
            return getTechinfoService.getTechinfoByStandardNo(standardNo);
        } catch (IllegalArgumentException e) {
            Map<String, Object> errorResult = new java.util.HashMap<>();
            errorResult.put("code", 400);
            errorResult.put("message", e.getMessage());
            errorResult.put("standardInfo", null);
            errorResult.put("termDefinitions", null);
            return errorResult;
        } catch (Exception e) {
            Map<String, Object> errorResult = new java.util.HashMap<>();
            errorResult.put("code", 500);
            errorResult.put("message", "查询失败：" + e.getMessage());
            errorResult.put("standardInfo", null);
            errorResult.put("termDefinitions", null);
            return errorResult;
        }
    }
}