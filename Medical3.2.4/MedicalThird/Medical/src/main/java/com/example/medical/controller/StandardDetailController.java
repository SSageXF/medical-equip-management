package com.example.medical.controller;



import com.example.medical.service.StandardDetailService;
import com.example.medical.service.StandardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/standard")
public class StandardDetailController {

    @Autowired
    private StandardDetailService standardService;



    //查询标准编号对应的所有附录
    @GetMapping("/detail")
    public Map<String, Object> getStandardDeatil(@RequestParam String standard_no) {
        Map<String, Object> response = new HashMap<>();

        // 1. 先校验标准编号格式（复用Service层已有校验逻辑）
        if (!standardService.validateStandardNoFormat(standard_no)) {
            response.put("code", 400);
            response.put("message", "请输入正确格式的标准编号（如 GB 15810-2019）");
            response.put("data", null);
            return response;
        }
        // 3. 获取包含appendix_id和appendix_data的列表
        List<Map<String, Object>> appendixList = standardService.searchAppendixData(standard_no);

        if(appendixList != null && !appendixList.isEmpty()) {
            // 4. 构造details数组（直接提取Map中的id和data，无需模拟）
            List<Map<String, Object>> details = new ArrayList<>();
            for (Map<String, Object> appendix : appendixList) {
                Map<String, Object> detail = new HashMap<>();
                // 从数据库查询结果中提取真实的appendix_id（tinyint类型，自动转为Integer）
                detail.put("appendix_id", appendix.get("appendix_id"));
                // 提取附件内容
                detail.put("appendix_data", appendix.get("appendix_data"));
                details.add(detail);
            }

            // 5. 按指定格式封装响应数据
            Map<String, Object> data = new HashMap<>();
            data.put("standard_no", standard_no);
            data.put("appendix_count", details.size()); // 附件数量=列表长度
            data.put("details", details);

            // 6. 返回结果
            response.put("code", 200);
            response.put("message", details.isEmpty() ? "该标准无附件数据" : "查看成功");
            response.put("data", data);


        }else {
            response.put("code", 404);
            response.put("message", "未查询到该标准，请检查编号格式或年代号");
            response.put("data", null);
        }
        return response;
    }
}