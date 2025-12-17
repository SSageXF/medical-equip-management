package com.example.medical.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

@Mapper
public interface AddStandardMapper {

    /**
     * 插入标准主表数据
     */
    @Insert("INSERT INTO std_standard (standard_no, standard_name, input_time, appendix_count) " +
            "VALUES (#{standard_no}, #{standard_name}, #{input_time}, #{appendix_count})")
    int insertStandard(Map<String, Object> params);

    /**
     * 插入标准详情数据
     */
    @Insert("INSERT INTO std_standard_detail (standard_no, appendix_id, appendix_data) " +
            "VALUES (#{standard_no}, #{appendix_id}, #{appendix_data})")
    int insertStandardDetail(Map<String, Object> params);

    /**
     * 根据标准编号检查是否存在
     */
    @Select("SELECT COUNT(*) FROM std_standard WHERE standard_no = #{standardNo}")
    boolean existsByStandardNo(String standardNo);
}