package com.example.medical.controller;

import com.example.medical.service.StandardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/standard")
public class StandardController {

    @Autowired
    private StandardService standardService;

    @GetMapping("/search")
    public Map<String, Object> standardSearch(@RequestParam String standard_no) {
        Map<String, Object> response = new HashMap<>();

        // 1. 验证格式
        if (!standardService.validateStandardNoFormat(standard_no)) {
            response.put("code", 400);
            response.put("message", "请输入正确格式的标准编号（如 GB 15810-2019）");
            response.put("data", null);
            return response;
        }

        // 2. 检索标准
        Map<String, Object> standard = standardService.searchStandard(standard_no);

        // 3. 返回结果
        if (standard != null && !standard.isEmpty()) {
            response.put("code", 200);
            response.put("message", "检索成功");

            Map<String, Object> data = new HashMap<>();
            data.put("fileId", standard.get("file_id"));
            data.put("standard_no", standard.get("standard_no"));
            data.put("standard_name", standard.get("standard_name"));
            data.put("input_time", standard.get("create_time"));

            response.put("data", data);
        } else {
            response.put("code", 404);
            response.put("message", "未查询到该标准，请检查编号格式或年代号");
            response.put("data", null);
        }

        return response;
    }
}