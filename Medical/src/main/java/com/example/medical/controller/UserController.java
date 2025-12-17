package com.example.medical.controller;

import com.example.medical.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 修改自身密码接口（4.1.1功能）
     * @param userId 用户ID（前端传入参数名为"user_id"）
     * @param oldPassword 旧密码（前端传入参数名为"old_password"）
     * @param newPassword 新密码（前端传入参数名为"new_password"）
     * @return Map格式响应
     */
    @PostMapping("/password")
    public Map<String, Object> updateOwnPassword(
            // 唯一正确的user_id出现位置：@RequestParam内的字符串
            @RequestParam("user_id") String userId,
            @RequestParam("old_password") String oldPassword,
            @RequestParam("new_password") String newPassword) {

        Map<String, Object> response = new HashMap<>();

        // 参数校验：用后端变量名userId，无user_id
        System.out.println(userId);
        System.out.println(oldPassword);
        System.out.println(newPassword);

        if (userId == null || userId.trim().isEmpty()
                || oldPassword == null || oldPassword.trim().isEmpty()
                || newPassword == null || newPassword.trim().isEmpty()) {
            response.put("code", 400);
            response.put("message", "用户ID、旧密码、新密码不能为空");
            response.put("data", null);
            return response;
        }

        // 调用Service：传后端变量名userId，无user_id
        int resultCode = userService.updateOwnPassword(userId, oldPassword, newPassword);

        // 响应处理：无user_id
        switch (resultCode) {
            case 1:
                response.put("code", 200);
                response.put("message", "密码重置成功");
                response.put("data", null);
                break;
            case 2:
                response.put("code", 400);
                response.put("message", "原密码错误，请重新输入");
                response.put("data", null);
                break;
            case 3:
                response.put("code", 400);
                response.put("message", "新密码不能与原密码相同，请重新输入");
                response.put("data", null);
                break;
            case 0:
                response.put("code", 404);
                response.put("message", "用户不存在，请确认用户ID");
                response.put("data", null);
                break;
            default:
                response.put("code", 500);
                response.put("message", "修改失败，请重试");
                response.put("data", null);
        }

        return response;
    }
}