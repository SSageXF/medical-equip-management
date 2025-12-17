package com.example.medical.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

@Mapper
public interface StandardMapper {

    @Select("SELECT * FROM excel_standard_info WHERE standard_no = #{standardNo}")
    Map<String, Object> selectByStandardNo(@Param("standardNo") String standardNo);

    @Select("SELECT COUNT(*) FROM std_standard WHERE standard_no = #{standardNo}")
    int existsByStandardNo(@Param("standardNo") String standardNo);
}