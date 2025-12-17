package com.example.medical.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface GetWordListMapper {

    // 根据标准号查询file_id
    @Select("SELECT file_id FROM excel_standard_info WHERE standard_no = #{standardNo}")
    Long getWordListGetFileIdByStandardNo(@Param("standardNo") String standardNo);

    // 获取excel_appendix表字段信息
    @Select("DESCRIBE excel_appendix")
    List<Map<String, Object>> getWordListGetAppendixColumns();

    // 获取excel_file_record表字段信息
    @Select("DESCRIBE excel_file_record")
    List<Map<String, Object>> getWordListGetFileRecordColumns();

    // 获取excel_foreword表字段信息
    @Select("DESCRIBE excel_foreword")
    List<Map<String, Object>> getWordListGetForewordColumns();

    // 获取excel_inspection_requirement表字段信息
    @Select("DESCRIBE excel_inspection_requirement")
    List<Map<String, Object>> getWordListGetInspectionRequirementColumns();

    // 获取excel_other_requirement表字段信息
    @Select("DESCRIBE excel_other_requirement")
    List<Map<String, Object>> getWordListGetOtherRequirementColumns();

    // 获取excel_standard_info表字段信息
    @Select("DESCRIBE excel_standard_info")
    List<Map<String, Object>> getWordListGetStandardInfoColumns();

    // 获取excel_term_definition表字段信息
    @Select("DESCRIBE excel_term_definition")
    List<Map<String, Object>> getWordListGetTermDefinitionColumns();
}