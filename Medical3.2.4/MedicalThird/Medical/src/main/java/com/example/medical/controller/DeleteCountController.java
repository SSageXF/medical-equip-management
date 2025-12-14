package com.example.medical.controller;

import com.example.medical.service.DeleteCountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/deleteCount")
public class DeleteCountController {

    @Autowired
    private DeleteCountService deleteCountService;

    /**
     * 根据用户ID删除账号
     * @param user_id 要删除的用户ID
     * @return 统一格式的响应结果
     */
    @GetMapping("/deleteCount")
    public Map<String, Object> deleteUserAccount(@RequestParam String user_id) {
        Map<String, Object> response = new HashMap<>();

        // 1. 校验参数（基础非空校验，可根据实际需求扩展）
        if (user_id == null || user_id.trim().isEmpty()) {
            response.put("code", 400);
            response.put("message", "用户ID不能为空");
            response.put("data", null);
            return response;
        }

        // 2. 调用Service层执行删除操作
        boolean deleteSuccess = deleteCountService.deleteUserAccount(user_id);

        // 3. 根据删除结果构造响应
        if (deleteSuccess) {
            response.put("code", 200);
            response.put("message", "账号删除成功");
            response.put("data", null); // 删除操作无返回数据，设为null
        } else {
            response.put("code", 404);
            response.put("message", "未找到该用户，删除失败");
            response.put("data", null);
        }

        return response;
    }
}