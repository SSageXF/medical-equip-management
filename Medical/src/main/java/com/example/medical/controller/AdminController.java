package com.example.medical.controller;

import com.example.medical.service.AdminUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员功能控制器（4.1.2管理员功能模块）
 * 风格与现有UserController、DeleteCountController一致
 */
@RestController
public class AdminController {
    // 注入普通Service类（不再是接口，与现有项目风格一致）
    @Autowired
    private AdminUserService adminUserService;

    /**
     * 1. 查看所有账号（需求文档2.1）
     * 接口路径：/checkCount/checkCount（GET），无参数
     */
    @GetMapping("/checkCount/checkCount")
    public Map<String, Object> checkAllCount() {
        Map<String, Object> response = new HashMap<>();
        // 调用Service普通类的方法
        List<Map<String, Object>> userList = adminUserService.getAllUserAccounts();

        // 模仿StandardController的响应格式：code+message+数据
        if (userList != null && !userList.isEmpty()) {
            response.put("code", 200);
            response.put("message", "查询成功");
            response.put("counts", userList); // 严格对齐需求：返回counts数组
        } else {
            response.put("code", 404);
            response.put("message", "暂无用户账号数据");
            response.put("counts", null);
        }
        return response;
    }

    /**
     * 2. 新增账号（需求文档2.2）
     * 接口路径：/addCount/addCount（POST），参数与需求完全一致
     */
    @PostMapping("/addCount/addCount")
    public Map<String, Object> addCount(
            @RequestParam("user_id") String userId,
            @RequestParam("user_name") String userName,
            @RequestParam("password") String password,
            @RequestParam("role") Integer role) {
        Map<String, Object> response = new HashMap<>();
        // 调用Service普通类的方法，获取结果码
        int resultCode = adminUserService.createUserAccount(userId, userName, password, role);

        // 模仿UserController的结果码处理逻辑
        switch (resultCode) {
            case 1:
                response.put("code", 200);
                response.put("message", "账户添加成功");
                break;
            case -1:
                response.put("code", 400);
                response.put("message", "用户ID、用户名、初始密码、角色均不能为空");
                break;
            case -2:
                response.put("code", 409); // 冲突：ID已存在
                response.put("message", "该用户ID已存在，请重新分配");
                break;
            case -3:
                response.put("code", 400);
                response.put("message", "角色无效（可选2-6：2=数据输入员，3=业务人员，4=质量人员，5=设备人员，6=实验室人员）");
                break;
            default:
                response.put("code", 500);
                response.put("message", "账户添加失败，请重试");
        }
        response.put("data", null); // 新增功能无数据返回，与需求一致
        return response;
    }
}