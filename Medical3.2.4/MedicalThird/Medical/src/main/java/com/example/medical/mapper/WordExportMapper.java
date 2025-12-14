package com.example.medical.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface WordExportMapper {

    // 根据标准号查询file_id
    @Select("SELECT file_id FROM excel_standard_info WHERE standard_no = #{standardNo}")
    Long getFileIdByStandardNo(@Param("standardNo") String standardNo);

    // 获取standard_info表数据
    @Select("<script>SELECT <if test='fields != null and fields.size() > 0'><foreach collection='fields' item='field' separator=','>#{field}</foreach></if><if test='fields == null or fields.size() == 0'>*</if> FROM excel_standard_info WHERE file_id = #{fileId}</script>")
    List<Map<String, Object>> getStandardInfoData(@Param("fileId") Long fileId, @Param("fields") List<String> fields);

    // 获取foreword表数据
    @Select("<script>SELECT <if test='fields != null and fields.size() > 0'><foreach collection='fields' item='field' separator=','>#{field}</foreach></if><if test='fields == null or fields.size() == 0'>*</if> FROM excel_foreword WHERE file_id = #{fileId}</script>")
    List<Map<String, Object>> getForewordData(@Param("fileId") Long fileId, @Param("fields") List<String> fields);

    // 获取term_definition表数据
    @Select("<script>SELECT <if test='fields != null and fields.size() > 0'><foreach collection='fields' item='field' separator=','>#{field}</foreach></if><if test='fields == null or fields.size() == 0'>*</if> FROM excel_term_definition WHERE file_id = #{fileId}</script>")
    List<Map<String, Object>> getTermDefinitionData(@Param("fileId") Long fileId, @Param("fields") List<String> fields);

    // 获取inspection_requirement表数据列表
    @Select("<script>SELECT <if test='fields != null and fields.size() > 0'><foreach collection='fields' item='field' separator=','>#{field}</foreach></if><if test='fields == null or fields.size() == 0'>*</if> FROM excel_inspection_requirement WHERE file_id = #{fileId} ORDER BY sort_order ASC</script>")
    List<Map<String, Object>> getInspectionRequirementData(@Param("fileId") Long fileId, @Param("fields") List<String> fields);

    // 获取other_requirement表数据列表
    @Select("<script>SELECT <if test='fields != null and fields.size() > 0'><foreach collection='fields' item='field' separator=','>#{field}</foreach></if><if test='fields == null or fields.size() == 0'>*</if> FROM excel_other_requirement WHERE file_id = #{fileId} ORDER BY sort_order ASC</script>")
    List<Map<String, Object>> getOtherRequirementData(@Param("fileId") Long fileId, @Param("fields") List<String> fields);

    // 获取appendix表数据列表
    @Select("<script>SELECT <if test='fields != null and fields.size() > 0'><foreach collection='fields' item='field' separator=','>#{field}</foreach></if><if test='fields == null or fields.size() == 0'>*</if> FROM excel_appendix WHERE file_id = #{fileId} ORDER BY sort_order ASC</script>")
    List<Map<String, Object>> getAppendixData(@Param("fileId") Long fileId, @Param("fields") List<String> fields);

    // 获取file_record表数据
    @Select("<script>SELECT <if test='fields != null and fields.size() > 0'><foreach collection='fields' item='field' separator=','>#{field}</foreach></if><if test='fields == null or fields.size() == 0'>*</if> FROM excel_file_record WHERE file_id = #{fileId}</script>")
    List<Map<String, Object>> getFileRecordData(@Param("fileId") Long fileId, @Param("fields") List<String> fields);
}