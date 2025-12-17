package com.example.medical.mapper;

import com.example.medical.entity.ExcelTermDefinition;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface ExcelTermDefinitionMapper {

    @Insert("INSERT INTO excel_term_definition " +
            "(file_id, term_no, term_name, definition, sort_order) " +
            "VALUES " +
            "(#{fileId}, #{termNo}, #{termName}, #{definition}, #{sortOrder})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ExcelTermDefinition term);

    @Insert("<script>" +
            "INSERT INTO excel_term_definition " +
            "(file_id, term_no, term_name, definition, sort_order) " +
            "VALUES " +
            "<foreach collection='list' item='item' separator=','>" +
            "(#{item.fileId}, #{item.termNo}, #{item.termName}, " +
            "#{item.definition}, #{item.sortOrder})" +
            "</foreach>" +
            "</script>")
    int batchInsert(@Param("list") List<ExcelTermDefinition> list);

    @Select("SELECT * FROM excel_term_definition WHERE file_id = #{fileId} " +
            "ORDER BY term_no")
    List<ExcelTermDefinition> selectByFileId(@Param("fileId") Long fileId);

    @Delete("DELETE FROM excel_term_definition WHERE file_id = #{fileId}")
    int deleteByFileId(@Param("fileId") Long fileId);

    @Select("SELECT COUNT(*) FROM excel_term_definition WHERE file_id = #{fileId}")
    int countByFileId(@Param("fileId") Long fileId);
}