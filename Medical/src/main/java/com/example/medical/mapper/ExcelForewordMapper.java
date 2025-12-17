package com.example.medical.mapper;

import com.example.medical.entity.ExcelForeword;
import org.apache.ibatis.annotations.*;

@Mapper
public interface ExcelForewordMapper {

    @Insert("INSERT INTO excel_foreword " +
            "(file_id, foreword_content, introduction, scope_content, " +
            "normative_references, naming_content) " +
            "VALUES " +
            "(#{fileId}, #{forewordContent}, #{introduction}, #{scopeContent}, " +
            "#{normativeReferences}, #{namingContent})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ExcelForeword foreword);

    @Select("SELECT * FROM excel_foreword WHERE file_id = #{fileId}")
    ExcelForeword selectByFileId(@Param("fileId") Long fileId);

    @Delete("DELETE FROM excel_foreword WHERE file_id = #{fileId}")
    int deleteByFileId(@Param("fileId") Long fileId);

    @Update("UPDATE excel_foreword SET " +
            "foreword_content = #{forewordContent}, " +
            "introduction = #{introduction}, " +
            "scope_content = #{scopeContent}, " +
            "normative_references = #{normativeReferences}, " +
            "naming_content = #{namingContent} " +
            "WHERE file_id = #{fileId}")
    int updateByFileId(ExcelForeword foreword);
}