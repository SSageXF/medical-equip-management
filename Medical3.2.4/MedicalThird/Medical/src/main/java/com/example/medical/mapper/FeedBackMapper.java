package com.example.medical.mapper;



import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 数据输入员反馈相关数据库操作
 */
@Mapper
public interface FeedBackMapper {

    /**
     * 根据错误ID更新错误状态和关联文件编号
     * @param errorId 错误唯一标识
     * @param errorStatus 错误修改状态
     * @param standNo 关联文件编号（可选，允许为null）
     * @return 影响的记录数
     */
    @Update("UPDATE biz_error_basic " +
            "SET error_status = #{errorStatus}, stand_no = #{standNo} " +
            "WHERE error_id = #{errorId}")
    int updateErrorStatusById(@Param("errorId") Integer errorId,
                              @Param("errorStatus") String errorStatus,
                              @Param("standNo") String standNo);
}