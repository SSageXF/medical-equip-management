package com.example.medical.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ChangeStandardMapper {

    /**
     * 更新附录数据
     * @param standardNo 标准编号
     * @param appendixId 附录ID
     * @param appendixData 新的附录内容
     * @return 更新结果
     */
    @Update("UPDATE std_standard_detail SET appendix_data = #{appendixData} " +
            "WHERE standard_no = #{standardNo} AND appendix_id = #{appendixId}")
    int updateAppendixData(String standardNo, Integer appendixId, String appendixData);

    /**
     * 检查指定的标准附录是否存在
     * @param standardNo 标准编号
     * @param appendixId 附录ID
     * @return 是否存在
     */
    @Select("SELECT COUNT(*) FROM std_standard_detail " +
            "WHERE standard_no = #{standardNo} AND appendix_id = #{appendixId}")
    boolean existsByStandardNoAndAppendixId(String standardNo, Integer appendixId);
}