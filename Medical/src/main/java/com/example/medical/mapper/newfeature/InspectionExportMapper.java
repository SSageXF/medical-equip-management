package com.example.medical.mapper.newfeature;

import com.example.medical.dto.newfeature.InspectionExportDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface InspectionExportMapper {

    /**
     * 查询基础数据（通过file_id和project_no双字段关联设备表）
     */
    @Select("<script>" +
            "SELECT " +
            "esi.standard_no AS standardNo, " +  // 标准编号
            "esi.standard_name AS standardName, " +  // 标准名称
            "eir.project_no AS projectNo, " +  // 项目条款
            "eir.project_name AS projectName, " +  // 项目名称
            "eir.project_requirement AS projectRequirement, " +  // 项目要求
            "eeu.use_equipment AS useEquipment, " +  // 使用设备（按项目匹配）
            "'' AS projectMethod, " +  // 项目方法（后续填充）
            "'' AS notes " +  // 注意事项（暂空）
            "FROM " +
            "excel_inspection_requirement eir " +  // 检验要求表（主表）
            "LEFT JOIN excel_standard_info esi " +  // 关联标准信息表
            "ON eir.file_id = esi.file_id " +  // 按file_id关联
            "LEFT JOIN excel_equipment_usage eeu " +  // 关联使用设备表（新表结构）
            "ON eir.file_id = eeu.file_id " +  // 双字段关联：文件ID
            "AND eir.project_no = eeu.project_no " +  // 双字段关联：项目编号（新增字段）
            "WHERE " +
            "eir.file_id = #{fileId} " +  // 限定文件ID
            "AND eir.project_no IN " +  // 限定项目编号列表
            "<foreach collection='projectNos' item='no' open='(' separator=',' close=')'>" +
            "#{no}" +
            "</foreach> " +
            "ORDER BY " +
            "eir.sort_order ASC" +  // 按排序字段排序
            "</script>")
    List<InspectionExportDTO> selectExportBaseData(
            @Param("fileId") Long fileId,
            @Param("projectNos") List<String> projectNos
    );

    /**
     * 查询附录原文
     */
    @Select("<script>" +
            "SELECT appendix_content " +
            "FROM excel_appendix " +
            "WHERE file_id = #{fileId} " +
            "AND appendix_code IN " +
            "<foreach collection='appendixCodes' item='code' open='(' separator=',' close=')'>" +
            "#{code}" +
            "</foreach> " +
            "ORDER BY sort_order ASC" +
            "</script>")
    List<String> selectAppendixContents(
            @Param("fileId") Long fileId,
            @Param("appendixCodes") List<String> appendixCodes
    );

    /**
     * 从试验方法表查询项目方法
     */
    @Select("SELECT test_method FROM excel_test_method WHERE file_id = #{fileId} AND project_no = #{projectNo}")
    String selectTestMethod(@Param("fileId") Long fileId, @Param("projectNo") String projectNo);
}