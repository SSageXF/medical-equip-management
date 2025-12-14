package com.example.medical.service;

import com.example.medical.mapper.ChangePasswordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 用户密码修改相关服务
 */
@Service
public class ChangePasswordService {

    @Autowired
    private ChangePasswordMapper changePasswordMapper;

    /**
     * 根据用户ID修改密码
     * @param userId 用户ID
     * @param newPassword 新密码
     * @return 是否修改成功
     */
    public boolean changePassword(String userId, String newPassword) {
        // 调用Mapper执行更新操作
        int affectedRows = changePasswordMapper.updatePasswordByUserId(userId, newPassword);

        // 如果受影响的行数大于0，说明修改成功
        return affectedRows > 0;
    }
}