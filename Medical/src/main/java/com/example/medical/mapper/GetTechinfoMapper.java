package com.example.medical.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface GetTechinfoMapper {

    /**
     * 根据标准号查询标准基本信息
     * @param standardNo 标准号
     * @return 标准基本信息
     */
    @Select("SELECT standard_no, standard_name, english_name, iso_standard_ref, publish_date, implement_date " +
            "FROM excel_standard_info " +
            "WHERE standard_no = #{standardNo}")
    Map<String, Object> selectStandardInfoByStandardNo(@Param("standardNo") String standardNo);

    /**
     * 根据file_id查询对应的术语和定义
     * @param fileId 文件ID
     * @return 术语和定义列表
     */
    @Select("SELECT file_id, term_name, definition " +
            "FROM excel_term_definition " +
            "WHERE file_id = #{fileId} " +
            "ORDER BY sort_order")
    List<Map<String, Object>> selectTermDefinitionsByFileId(@Param("fileId") Long fileId);

    /**
     * 根据标准号查询file_id
     * @param standardNo 标准号
     * @return 文件ID
     */
    @Select("SELECT file_id FROM excel_standard_info WHERE standard_no = #{standardNo}")
    Long selectFileIdByStandardNo(@Param("standardNo") String standardNo);
}