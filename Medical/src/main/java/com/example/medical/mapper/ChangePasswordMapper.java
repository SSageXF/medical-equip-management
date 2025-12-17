package com.example.medical.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 用户密码修改相关 Mapper 接口
 */
@Mapper
public interface ChangePasswordMapper {

    /**
     * 根据 user_id 更新用户密码
     * @param userId 用户ID
     * @param newPassword 新密码
     * @return 受影响的行数（1表示更新成功，0表示未找到对应用户）
     */
    @Update("UPDATE sys_user SET password = #{newPassword} WHERE user_id = #{userId}")
    int updatePasswordByUserId(@Param("userId") String userId, @Param("newPassword") String newPassword);
}