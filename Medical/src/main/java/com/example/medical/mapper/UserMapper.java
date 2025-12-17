package com.example.medical.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import java.util.Map;

@Mapper
public interface UserMapper {

    /**
     * 根据用户ID查询密码（仅查password字段，用于验证旧密码）
     * @param userId 用户唯一ID（应sys_user表的user_id）
     * @return 含password的Map（键为"password"），无数据则返回null
     */
    @Select("SELECT password FROM sys_user WHERE user_id = #{userId}")
    Map<String, Object> selectPasswordByUserId(@Param("userId") String userId);

    /**
     * 更新用户密码
     * @param userId 用户唯一ID
     * @param newPassword 加密后的新密码
     * @return 受影响行数（1=成功，0=用户不存在）
     */
    @Update("UPDATE sys_user SET password = #{newPassword}, update_time = CURRENT_TIMESTAMP WHERE user_id = #{userId}")
    int updatePasswordByUserId(@Param("userId") String userId, @Param("newPassword") String newPassword);

    /**
     * 根据用户名和密码查询用户（用于登录验证）
     * @param username 用户名
     * @param password 密码
     * @return 用户信息Map，包含user_id等字段，无数据则返回null
     */
    @Select("SELECT user_id, password, user_name, role FROM sys_user WHERE user_id = #{username} AND password = #{password}")
    Map<String, Object> selectUserByUsernameAndPassword(@Param("username") String username, @Param("password") String password);
}