package com.example.medical.service;

import com.example.medical.mapper.AdminUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

/**
 * 管理员用户操作Service（普通类，无接口，与现有UserService风格一致）
 * 4.1.2管理员功能：查看所有账号、新增账号
 */
@Service
public class AdminUserService {
    // 注入管理员专属Mapper（独立于UserMapper，不影响现有功能）
    @Autowired
    private AdminUserMapper adminUserMapper;

    /**
     * 功能1：查看所有用户账号
     * @return 所有用户列表（含user_id、user_name、role），无数据返回空列表
     */
    public List<Map<String, Object>> getAllUserAccounts() {
        // 调用Mapper查询所有用户，按角色排序（SQL已加ORDER BY role）
        return adminUserMapper.selectAllUsers();
    }

    /**
     * 功能2：新增用户账号（分配ID、初始密码、角色）
     * @param userId 管理员分配的唯一用户ID
     * @param userName 用户名（真实姓名）
     * @param initialPassword 初始密码
     * @param role 角色编码（2-6，对应需求文档角色）
     * @return 结果码：1=成功，-1=参数为空，-2=ID已存在，-3=角色无效（非2-6）
     */
    public int createUserAccount(String userId, String userName, String initialPassword, Integer role) {
        // 1. 基础参数非空校验（模仿UserService的校验逻辑）
        if (userId == null || userId.trim().isEmpty()
                || userName == null || userName.trim().isEmpty()
                || initialPassword == null || initialPassword.trim().isEmpty()
                || role == null) {
            return -1;
        }

        // 2. 校验用户ID唯一性（防重复分配）
        if (adminUserMapper.countByUserId(userId) > 0) {
            return -2;
        }

        // 3. 校验角色有效性（仅允许2-6，不允许新增管理员角色1）
        if (role < 2 || role > 6) {
            return -3;
        }

        // 4. 执行新增操作（与现有项目保持密码明文存储）
        return adminUserMapper.insertUser(userId, userName, initialPassword, role);
    }
}