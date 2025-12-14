// medical/mapper/newfeature/ProjectMapper.java
package com.example.medical.mapper.newfeature;

import com.example.medical.dto.newfeature.ExportProjectDTO;
import com.example.medical.entity.newfeature.ProjectListItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface ProjectMapper {

    /**
     * 获取项目列表（检验要求+其他要求）
     */
    @Select("<script>" +
            "SELECT " +
            "eir.file_id as fileId, " +
            "esi.standard_no as standardNo, " +
            "esi.standard_name as standardName, " +
            "eir.project_no as projectNo, " +
            "eir.project_name as projectName " +
            "FROM excel_inspection_requirement eir " +
            "LEFT JOIN excel_standard_info esi ON eir.file_id = esi.file_id " +
            "<where>" +
            "   <if test='fileId != null'>eir.file_id = #{fileId}</if>" +
            "</where>" +
            "UNION ALL " +
            "SELECT " +
            "eor.file_id as fileId, " +
            "esi.standard_no as standardNo, " +
            "esi.standard_name as standardName, " +
            "eor.project_no as projectNo, " +
            "eor.project_name as projectName " +
            "FROM excel_other_requirement eor " +
            "LEFT JOIN excel_standard_info esi ON eor.file_id = esi.file_id " +
            "<where>" +
            "   <if test='fileId != null'>eor.file_id = #{fileId}</if>" +
            "</where>" +
            "ORDER BY fileId, projectNo" +
            "</script>")
    List<ProjectListItem> selectProjectList(@Param("fileId") Long fileId);

    /**
     * 根据fileIds和字段列表查询导出数据
     */
    @Select("<script>" +
            "SELECT DISTINCT " +
            "esi.file_id as fileId " + // 从主表取fileId，避免LEFT JOIN导致的null
            // 只有fields非空时，才拼接后续字段（避免多余逗号）
            "<if test='fields != null and fields.size > 0'>" +
            "   , " +
            "   <foreach collection='fields' item='field' separator=','> " +
            "       <choose> " +
            "           <when test='field == \"项目编号\"'>COALESCE(eir.project_no, eor.project_no) as projectNo</when> " +
            "           <when test='field == \"项目名称\"'>COALESCE(eir.project_name, eor.project_name) as projectName</when> " +
            "           <when test='field == \"项目要求\"'>COALESCE(eir.project_requirement, eor.project_requirement) as projectRequirement</when> " +
            "           <when test='field == \"使用设备\"'>'' as useEquipment</when> " +
            "           <when test='field == \"项目方法\"'>'' as projectMethod</when> " +
            "           <when test='field == \"标准编号\"'>esi.standard_no as standardNo</when> " +
            "           <when test='field == \"标准名称\"'>esi.standard_name as standardName</when> " +
            "           <!-- 新增：字段不匹配时，默认返回空字符串（避免SQL报错） -->" +
            "           <otherwise>'' as ${field != null ? field.replaceAll(' ', '') : 'unknownField'}</otherwise> " +
            "       </choose> " +
            "   </foreach> " +
            "</if> " +
            "FROM excel_standard_info esi " +
            "LEFT JOIN excel_inspection_requirement eir ON esi.file_id = eir.file_id " +
            "LEFT JOIN excel_other_requirement eor ON esi.file_id = eor.file_id " +
            // 只有fileIds非空时，才拼接WHERE条件（避免IN()空括号）
            "<if test='fileIds != null and fileIds.size > 0'>" +
            "WHERE esi.file_id IN " +
            "<foreach collection='fileIds' item='fileId' open='(' separator=',' close=')'>" +
            "   #{fileId}" +
            "</foreach>" +
            "</if>" +
            "</script>")
    List<ExportProjectDTO> selectExportProjectsByFields(
            @Param("fileIds") List<Long> fileIds,
            @Param("fields") List<String> fields);
    @Select("SELECT appendix_content " +
            "FROM excel_appendix " +
            "WHERE file_id = #{fileId} AND appendix_code = #{appendixCode} " +
            "LIMIT 1")
    String selectAppendixContent(@Param("fileId") Long fileId, @Param("appendixCode") String appendixCode);
}