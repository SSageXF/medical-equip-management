// medical/mapper/newfeature/ProjectMapper.java
package com.example.medical.mapper.newfeature;

import com.example.medical.dto.newfeature.ExportProjectDTO;
import com.example.medical.entity.newfeature.ProjectListItem;
import com.example.medical.entity.newfeature.SelectedProjectRequest;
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
     * 根据所选项目(fileId+projectNo)和字段列表查询导出数据
     */
    @Select("<script>" +
            "SELECT DISTINCT " +
            "p.file_id as fileId " +
            "<if test='fields != null and fields.size() > 0'>," +
            "   <foreach collection='fields' item='field' separator=','> " +
            "       <choose> " +
            "           <when test='field == \"项目编号\"'>p.project_no as projectNo</when> " +
            "           <when test='field == \"项目名称\"'>p.project_name as projectName</when> " +
            "           <when test='field == \"项目要求\"'>p.project_requirement as projectRequirement</when> " +
            "           <when test='field == \"使用设备\"'>eeu.use_equipment as useEquipment</when> " +
            "           <when test='field == \"项目方法\"'>'' as projectMethod</when> " +
            "           <when test='field == \"标准编号\"'>esi.standard_no as standardNo</when> " +
            "           <when test='field == \"标准名称\"'>esi.standard_name as standardName</when> " +
            "       </choose> " +
            "   </foreach> " +
            "</if> " +
            "FROM (" +
            "   SELECT file_id, project_no, project_name, project_requirement FROM excel_inspection_requirement " +
            "   UNION ALL " +
            "   SELECT file_id, project_no, project_name, project_requirement FROM excel_other_requirement " +
            ") p " +
            "LEFT JOIN excel_standard_info esi ON p.file_id = esi.file_id " +
            "LEFT JOIN excel_equipment_usage eeu ON p.file_id = eeu.file_id AND p.project_no = eeu.project_no " +
            "WHERE " +
            "<foreach collection='selectedProjects' item='sp' separator=' OR '>" +
            "   (p.file_id = #{sp.fileId} AND p.project_no = #{sp.projectNo})" +
            "</foreach>" +
            "</script>")
    List<ExportProjectDTO> selectExportProjectsByFields(
            @Param("selectedProjects") List<SelectedProjectRequest> selectedProjects,
            @Param("fields") List<String> fields);
    /**
     * 根据fileId和附录代码查询附录内容
     */
    @Select("SELECT appendix_content " +
            "FROM excel_appendix " +
            "WHERE file_id = #{fileId} AND appendix_code = #{appendixCode} " +
            "LIMIT 1")
    String selectAppendixContent(@Param("fileId") Long fileId, @Param("appendixCode") String appendixCode);
}