package com.example.medical.controller;

import com.example.medical.service.FeedBackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/feedback")
public class FeedBackController {

    @Autowired
    private FeedBackService feedBackService;

    // 直接接收三个参数：error_id（必填）、error_status（必填）、stand_no（可选）
    @PostMapping("/dataFixComplete")
    public Map<String, Object> sendDataFixComplete(
            // 必填参数：error_id（整数类型）
            @RequestParam Integer error_id,
            // 必填参数：error_status（字符串类型）
            @RequestParam String error_status,
            // 可选参数：stand_no（required=false 表示可传可不传）
            @RequestParam(required = false) String standard_no
    ) {
        Map<String, Object> response = new HashMap<>();

        // 校验逻辑（保留原提示，@RequestParam已确保必填项不为null，此处可冗余校验或直接省略）
        if (error_id == null) {
            response.put("code", 400);
            response.put("message", "error_id不能为空");
            return response;
        }
        if (error_status == null || error_status.trim().isEmpty()) {
            response.put("code", 400);
            response.put("message", "error_status不能为空");
            return response;
        }

        // 调用Service层（直接传参数，无需解析）
        boolean updateSuccess = feedBackService.updateErrorFixStatus(error_id, error_status, standard_no);

        // 构造响应结果
        if (updateSuccess) {
            response.put("code", 200);
            response.put("message", "发送成功");
        } else {
            response.put("code", 404);
            response.put("message", "未查询到对应错误记录，修改失败");
        }

        return response;
    }
}