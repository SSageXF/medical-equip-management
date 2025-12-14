package com.example.medical.controller;

import com.example.medical.service.GetWordListService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class GetWordListController {

    @Autowired
    private GetWordListService getWordListService;

    /**
     * 获取七个Excel相关表的字段信息
     * @param standard_no 标准号
     * @return 包含所有表字段信息的响应
     */
    @GetMapping("/api/get_word_list")
    public Map<String, Object> getWordList(@RequestParam("standard_no") String standard_no) {
        Map<String, Object> response = new HashMap<>();

        try {
            // 调用服务层方法
            Map<String, Object> data = getWordListService.getWordListByStandardNo(standard_no);

            // 封装成功响应
            response.put("code", 200);
            response.put("message", "查询成功");
            response.put("data", data);
        } catch (IllegalArgumentException e) {
            // 参数错误
            response.put("code", 400);
            response.put("message", e.getMessage());
            response.put("data", null);
        } catch (RuntimeException e) {
            // 业务逻辑错误
            response.put("code", 404);
            response.put("message", e.getMessage());
            response.put("data", null);
        } catch (Exception e) {
            // 其他错误
            response.put("code", 500);
            response.put("message", "服务器内部错误: " + e.getMessage());
            response.put("data", null);
        }

        return response;
    }
}