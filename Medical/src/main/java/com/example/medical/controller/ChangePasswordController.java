package com.example.medical.controller;

import com.example.medical.service.ChangePasswordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/changePassword")
public class ChangePasswordController {

    @Autowired
    private ChangePasswordService changePasswordService;

    /**
     * 根据用户ID修改密码
     * @param user_id 用户ID
     * @param new_password 新密码
     * @return 统一格式的响应结果
     */
    @GetMapping("/changePassword")
    public Map<String, Object> changePassword(@RequestParam String user_id, @RequestParam String new_password) {
        Map<String, Object> response = new HashMap<>();

        // 1. 基础参数校验
        if (user_id == null || user_id.trim().isEmpty() || new_password == null || new_password.trim().isEmpty()) {
            response.put("code", 400);
            response.put("message", "用户ID和新密码均不能为空");
            response.put("data", null);
            return response;
        }

        // 2. 调用Service层执行修改密码操作
        boolean isSuccess = changePasswordService.changePassword(user_id, new_password);

        // 3. 根据结果构造响应
        if (isSuccess) {
            response.put("code", 200);
            response.put("message", "密码修改成功");
        } else {
            response.put("code", 404);
            response.put("message", "未找到该用户，密码修改失败");
        }
        response.put("data", null);

        return response;
    }
}