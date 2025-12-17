package com.example.medical.mapper;

import com.example.medical.entity.ExcelAppendix;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface ExcelAppendixMapper {

    @Insert("INSERT INTO excel_appendix " +
            "(file_id, appendix_code, appendix_name, appendix_title, " +
            "appendix_content, appendix_type, sort_order) " +
            "VALUES " +
            "(#{fileId}, #{appendixCode}, #{appendixName}, #{appendixTitle}, " +
            "#{appendixContent}, #{appendixType}, #{sortOrder})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ExcelAppendix appendix);

    @Insert("<script>" +
            "INSERT INTO excel_appendix " +
            "(file_id, appendix_code, appendix_name, appendix_title, " +
            "appendix_content, appendix_type, sort_order) " +
            "VALUES " +
            "<foreach collection='list' item='item' separator=','>" +
            "(#{item.fileId}, #{item.appendixCode}, #{item.appendixName}, " +
            "#{item.appendixTitle}, #{item.appendixContent}, " +
            "#{item.appendixType}, #{item.sortOrder})" +
            "</foreach>" +
            "</script>")
    int batchInsert(@Param("list") List<ExcelAppendix> list);

    @Select("SELECT * FROM excel_appendix WHERE file_id = #{fileId} " +
            "ORDER BY appendix_code")
    List<ExcelAppendix> selectByFileId(@Param("fileId") Long fileId);

    @Delete("DELETE FROM excel_appendix WHERE file_id = #{fileId}")
    int deleteByFileId(@Param("fileId") Long fileId);

    @Delete("DELETE FROM excel_appendix WHERE file_id = #{fileId} AND appendix_code = #{appendixCode}")
    int deleteByFileIdAndCode(@Param("fileId") Long fileId, @Param("appendixCode") String appendixCode);

    @Select("SELECT COUNT(*) FROM excel_appendix WHERE file_id = #{fileId}")
    int countByFileId(@Param("fileId") Long fileId);

    @Select("SELECT COUNT(*) FROM excel_appendix WHERE file_id = #{fileId} AND appendix_code = #{appendixCode}")
    int countByFileIdAndCode(@Param("fileId") Long fileId, @Param("appendixCode") String appendixCode);
}