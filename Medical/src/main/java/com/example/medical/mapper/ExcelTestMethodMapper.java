package com.example.medical.mapper;

import com.example.medical.entity.ExcelTestMethod;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ExcelTestMethodMapper {

    @Insert("INSERT INTO excel_test_method " +
            "(file_id, project_no, project_name, test_method) " +
            "VALUES " +
            "(#{fileId}, #{projectNo}, #{projectName}, #{testMethod})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ExcelTestMethod testMethod);

    @Insert("<script>" +
            "INSERT INTO excel_test_method " +
            "(file_id, project_no, project_name, test_method) " +
            "VALUES " +
            "<foreach collection='list' item='item' separator=','>" +
            "(#{item.fileId}, #{item.projectNo}, #{item.projectName}, #{item.testMethod})" +
            "</foreach>" +
            "</script>")
    int batchInsert(@Param("list") List<ExcelTestMethod> testMethods);

    @Select("SELECT * FROM excel_test_method WHERE file_id = #{fileId}")
    List<ExcelTestMethod> selectByFileId(@Param("fileId") Long fileId);

    @Delete("DELETE FROM excel_test_method WHERE file_id = #{fileId}")
    int deleteByFileId(@Param("fileId") Long fileId);

    @Select("SELECT COUNT(*) FROM excel_test_method WHERE file_id = #{fileId}")
    int countByFileId(@Param("fileId") Long fileId);
}