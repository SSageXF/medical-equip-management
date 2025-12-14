package com.example.medical.mapper;

import com.example.medical.entity.ExcelOtherRequirement;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface ExcelOtherRequirementMapper {

    @Insert("INSERT INTO excel_other_requirement " +
            "(file_id, project_no, project_name, project_requirement, " +
            "requirement_type, sort_order) " +
            "VALUES " +
            "(#{fileId}, #{projectNo}, #{projectName}, #{projectRequirement}, " +
            "#{requirementType}, #{sortOrder})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ExcelOtherRequirement requirement);

    @Insert("<script>" +
            "INSERT INTO excel_other_requirement " +
            "(file_id, project_no, project_name, project_requirement, " +
            "requirement_type, sort_order) " +
            "VALUES " +
            "<foreach collection='list' item='item' separator=','>" +
            "(#{item.fileId}, #{item.projectNo}, #{item.projectName}, " +
            "#{item.projectRequirement}, #{item.requirementType}, #{item.sortOrder})" +
            "</foreach>" +
            "</script>")
    int batchInsert(@Param("list") List<ExcelOtherRequirement> list);

    @Select("SELECT * FROM excel_other_requirement WHERE file_id = #{fileId} " +
            "ORDER BY project_no")
    List<ExcelOtherRequirement> selectByFileId(@Param("fileId") Long fileId);

    @Delete("DELETE FROM excel_other_requirement WHERE file_id = #{fileId}")
    int deleteByFileId(@Param("fileId") Long fileId);

    @Select("SELECT COUNT(*) FROM excel_other_requirement WHERE file_id = #{fileId}")
    int countByFileId(@Param("fileId") Long fileId);
}
