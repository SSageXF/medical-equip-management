package com.example.medical.controller;

import com.example.medical.service.GetStandardNoListService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
public class GetStandardNoListController {

    @Autowired
    private GetStandardNoListService getStandardNoListService;

    /**
     * 获取所有标准编号列表
     * @return 包含标准编号列表的响应数据
     */
    @GetMapping("/api/get_standard_no_list")
    public Map<String, Object> getStandardNoList() {
        Map<String, Object> response = new HashMap<>();

        try {
            // 调用服务层方法获取标准编号列表
            List<String> standardNos = getStandardNoListService.getAllStandardNos();

            // 封装成功响应
            response.put("code", 200);
            response.put("message", "查询成功");
            response.put("data", standardNos);
        } catch (Exception e) {
            // 异常处理
            response.put("code", 500);
            response.put("message", "服务器内部错误: " + e.getMessage());
            response.put("data", null);
        }

        return response;
    }
}