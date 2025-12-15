package com.example.medical.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import java.util.List;
import java.util.Map;

@Mapper
public interface ErrorMapper {

    @Select("SELECT error_id, standard_no, standard_name, error_info, error_status FROM biz_error_basic")
    List<Map<String, Object>> selectAll();

    @Update("UPDATE std_standard_appendix SET appendix_data = #{appendixData} WHERE standard_no = #{standardNo} AND appendix_id = #{appendixId}")
    int updateAppendixData(@Param("standardNo") String standardNo, @Param("appendixId") Integer appendixId, @Param("appendixData") String appendixData);

    /**
     * 根据错误ID删除错误记录
     * @param errorId 错误ID
     * @return 受影响的行数
     */
    @Delete("DELETE FROM biz_error_basic WHERE error_id = #{errorId}")
    int deleteErrorById(@Param("errorId") Integer errorId);

    /**
     * 提交错误：将错误状态从0（待处理）更新为1（已提交）
     * @param errorId 错误ID
     * @return 受影响的行数
     */
    @Update("UPDATE biz_error_basic SET error_status = 1 WHERE error_id = #{errorId} AND error_status = 0")
    int submitError(@Param("errorId") Integer errorId);

    /**
     * 新增错误记录
     * @param standardNo 国标编号
     * @param standardName 国标名称
     * @param errorInfo 报错信息
     * @return 受影响的行数
     */
    @Insert("INSERT INTO biz_error_basic (standard_no, standard_name, error_info, error_status) " +
            "VALUES (#{standardNo}, #{standardName}, #{errorInfo}, 0)")
    int insertError(@Param("standardNo") String standardNo,
                    @Param("standardName") String standardName,
                    @Param("errorInfo") String errorInfo);

    /**
     * 兼容标准编号格式差异（空格、短横线-、en dash–、em dash— 等）：
     * 在 std_standard 中找到实际存在的 canonical standard_no，避免外键插入失败。
     */
    @Select(
            "SELECT standard_no " +
                    "FROM excel_standard_info " +
                    "WHERE REPLACE(REPLACE(REPLACE(standard_no, ' ', ''), '—', '-'), '–', '-') = " +
                    "      REPLACE(REPLACE(REPLACE(#{standardNo}, ' ', ''), '—', '-'), '–', '-') " +
                    "LIMIT 1"
    )
    String resolveCanonicalStandardNo(@Param("standardNo") String standardNo);
}

