package com.example.medical.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface GetStandardNoListMapper {

    /**
     * 查询所有标准编号
     * @return 标准编号列表
     */
    @Select("SELECT DISTINCT standard_no FROM excel_standard_info WHERE standard_no IS NOT NULL AND standard_no != ''")
    List<String> getAllStandardNos();
}