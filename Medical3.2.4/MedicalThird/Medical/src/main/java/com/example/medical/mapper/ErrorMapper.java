package com.example.medical.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import java.util.List;
import java.util.Map;

@Mapper
public interface ErrorMapper {

    @Select("SELECT error_id, standard_no, standard_name, error_info FROM biz_error_basic")
    List<Map<String, Object>> selectAll();

    @Update("UPDATE std_standard_appendix SET appendix_data = #{appendixData} WHERE standard_no = #{standardNo} AND appendix_id = #{appendixId}")
    int updateAppendixData(@Param("standardNo") String standardNo, @Param("appendixId") Integer appendixId, @Param("appendixData") String appendixData);
}

