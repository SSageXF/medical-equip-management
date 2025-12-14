package com.example.medical.controller;

import com.example.medical.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    /**
     * 用户登录接口 - 使用JSON格式
     */
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> request) {

        Map<String, Object> response = new HashMap<>();

        // 从请求体中获取参数
        String username = request.get("user_name");
        String password = request.get("password");

        System.out.println("收到登录请求 - 用户名: " + username + ", 密码: " + password);

        // 参数校验
        if (username == null || username.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {
            response.put("code", 400);
            response.put("message", "用户名和密码不能为空");
            response.put("data", null);
            return response;
        }

        // 调用Service层进行登录验证
        Map<String, Object> userInfo = userService.login(username, password);

        // 判断登录结果
        if (userInfo != null) {
            response.put("code", 200);
            response.put("message", "登录成功");
            Map<String, Object> data = new HashMap<>();
            data.put("user_id", userInfo.get("user_id"));
            data.put("role", userInfo.get("role"));
            response.put("data", data);
        } else {
            response.put("code", 401);
            response.put("message", "用户名或密码错误");
            response.put("data", null);
        }

        return response;
    }
}