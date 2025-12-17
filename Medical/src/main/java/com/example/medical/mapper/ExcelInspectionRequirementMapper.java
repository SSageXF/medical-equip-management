package com.example.medical.mapper;

import com.example.medical.entity.ExcelInspectionRequirement;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface ExcelInspectionRequirementMapper {

    @Insert("INSERT INTO excel_inspection_requirement " +
            "(file_id, project_no, project_name, project_requirement, " +
            "clause_type, parent_project_no, sort_order) " +
            "VALUES " +
            "(#{fileId}, #{projectNo}, #{projectName}, #{projectRequirement}, " +
            "#{clauseType}, #{parentProjectNo}, #{sortOrder})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ExcelInspectionRequirement requirement);

    @Insert("<script>" +
            "INSERT INTO excel_inspection_requirement " +
            "(file_id, project_no, project_name, project_requirement, " +
            "clause_type, parent_project_no, sort_order) " +
            "VALUES " +
            "<foreach collection='list' item='item' separator=','>" +
            "(#{item.fileId}, #{item.projectNo}, #{item.projectName}, " +
            "#{item.projectRequirement}, #{item.clauseType}, " +
            "#{item.parentProjectNo}, #{item.sortOrder})" +
            "</foreach>" +
            "</script>")
    int batchInsert(@Param("list") List<ExcelInspectionRequirement> list);

    @Select("SELECT * FROM excel_inspection_requirement WHERE file_id = #{fileId} " +
            "ORDER BY project_no")
    List<ExcelInspectionRequirement> selectByFileId(@Param("fileId") Long fileId);

    @Select("SELECT project_no, project_name, project_requirement " +
            "FROM excel_inspection_requirement " +
            "WHERE file_id = #{fileId} AND project_name LIKE CONCAT('%', #{keyword}, '%')")
    List<ExcelInspectionRequirement> searchByKeyword(@Param("fileId") Long fileId,
                                                     @Param("keyword") String keyword);

    @Delete("DELETE FROM excel_inspection_requirement WHERE file_id = #{fileId}")
    int deleteByFileId(@Param("fileId") Long fileId);

    @Select("SELECT COUNT(*) FROM excel_inspection_requirement WHERE file_id = #{fileId}")
    int countByFileId(@Param("fileId") Long fileId);
}