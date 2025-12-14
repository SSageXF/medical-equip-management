package com.example.medical.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Delete;

@Mapper
public interface DeleteCountMapper {

    //根据 user_id 删除用户账号
    @Delete("DELETE FROM sys_user WHERE user_id = #{userId}")
    int deleteUserByUserId(@Param("userId") String userId);
}