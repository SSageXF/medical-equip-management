package com.example.medical.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface StandardDetailMapper {


    Map<String, Object> selectByStandardNo(@Param("standardNo") String standardNo);
    //2.根据标准编号查询记录数，用于判断该编号是否存在。
    @Select("SELECT COUNT(*) FROM std_standard WHERE standard_no = #{standardNo}")
    int existsByStandardNo(@Param("standardNo") String standardNo);
    //3.查询标准编号对应的详细内容
    @Select("SELECT appendix_id, appendix_data FROM std_standard_appendix WHERE standard_no = #{standardNo} ORDER BY appendix_id")
    List<Map<String, Object>> selectAppendixDataByStandardNo(@Param("standardNo") String standardNo);
}