package com.example.medical.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Insert;
import java.util.List;
import java.util.Map;

/**
 * 管理员用户操作专属Mapper（4.1.2管理员功能）
 * 独立于UserMapper，仅处理管理员的用户查询、新增操作
 */
@Mapper
public interface AdminUserMapper {
    /**
     * 1. 管理员查询所有用户账号（含user_id、user_name、role）
     * @return 所有用户列表，无数据返回空列表
     */
    @Select("SELECT user_id, user_name, role FROM sys_user ORDER BY role ASC")
    List<Map<String, Object>> selectAllUsers();

    /**
     * 2. 管理员新增用户账号（分配ID、初始密码、角色）
     * @param userId 唯一用户ID（管理员分配）
     * @param userName 用户名（真实姓名）
     * @param password 初始密码（明文，与现有项目保持一致）
     * @param role 角色编码（2-数据输入员，3-业务人员，4-质量人员，5-设备人员，6-实验室人员）
     * @return 受影响行数（1=成功，0=失败）
     */
    @Insert("INSERT INTO sys_user (user_id, user_name, password, role, create_time, update_time) " +
            "VALUES (#{userId}, #{userName}, #{password}, #{role}, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)")
    int insertUser(
            @Param("userId") String userId,
            @Param("userName") String userName,
            @Param("password") String password,
            @Param("role") Integer role);

    /**
     * 3. 校验用户ID是否已存在（新增账号时防重复）
     * @param userId 待校验的用户ID
     * @return 1=存在，0=不存在
     */
    @Select("SELECT COUNT(*) FROM sys_user WHERE user_id = #{userId}")
    int countByUserId(@Param("userId") String userId);
}