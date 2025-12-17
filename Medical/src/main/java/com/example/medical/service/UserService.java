package com.example.medical.service;

import com.example.medical.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private StandardService standardService;

    /**
     * 验证旧密码是否正确
     * @param userId 用户ID
     * @param oldPassword 前端传入的旧密码（明文）
     * @return true=正确，false=错误/用户不存在
     */
    public boolean verifyOldPassword(String userId, String oldPassword) {
        // 1. 根据用户ID查数据库中的密码
        Map<String, Object> dbPasswordMap = userMapper.selectPasswordByUserId(userId);
        if (dbPasswordMap == null || dbPasswordMap.get("password") == null) {
            return false; // 用户不存在
        }
        // 2. 对比
        String dbPassword = dbPasswordMap.get("password").toString();
        return dbPassword.equals(oldPassword);
    }

    /**
     * 修改自身密码
     * @param userId 用户ID（当前登录用户）
     * @param oldPassword 旧密码（明文）
     * @param newPassword 新密码（明文）
     * @return 结果码：1=成功，2=旧密码错误，3=新密码与旧密码相同，0=用户不存在
     */
    public int updateOwnPassword(String userId, String oldPassword, String newPassword) {
        // 1. 校验新密码与旧密码是否相同
        if (oldPassword.equals(newPassword)) {
            return 3;
        }
        // 2. 验证旧密码正确性
        if (!verifyOldPassword(userId, oldPassword)) {
            return 2;
        }
        String encryptedNewPassword = newPassword;
        // 4. 执行更新
        return userMapper.updatePasswordByUserId(userId, encryptedNewPassword);
    }

    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return 用户信息Map，包含user_id、user_name、role等，如果登录失败则返回null
     */
    public Map<String, Object> login(String username, String password) {
            // 1. 根据用户名和密码查询用户
            Map<String, Object> user = userMapper.selectUserByUsernameAndPassword(username, password);
            
            // 2. 如果用户不存在或密码错误，返回null
            if (user == null ) {
                return null;
            }
            
            return user;
    }
}