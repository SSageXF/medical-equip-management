package com.example.medical.mapper;

import com.example.medical.entity.ExcelStandardInfo;
import org.apache.ibatis.annotations.*;

@Mapper
public interface ExcelStandardInfoMapper {

    @Insert("INSERT INTO excel_standard_info " +
            "(file_id, standard_no, standard_name, english_name, " +
            "iso_standard_ref, publish_date, implement_date) " +
            "VALUES " +
            "(#{fileId}, #{standardNo}, #{standardName}, #{englishName}, " +
            "#{isoStandardRef}, #{publishDate}, #{implementDate})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ExcelStandardInfo info);

    @Select("SELECT * FROM excel_standard_info WHERE file_id = #{fileId}")
    ExcelStandardInfo selectByFileId(@Param("fileId") Long fileId);

    @Select("SELECT * FROM excel_standard_info WHERE standard_no = #{standardNo}")
    ExcelStandardInfo selectByStandardNo(@Param("standardNo") String standardNo);

    @Delete("DELETE FROM excel_standard_info WHERE file_id = #{fileId}")
    int deleteByFileId(@Param("fileId") Long fileId);
}