package com.example.medical.mapper;

import com.example.medical.entity.ExcelEquipmentUsage;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface EquipmentUsageMapper {

    /**
     * 根据ID查询使用设备记录
     */
    @Select("SELECT id, file_id, project_no, use_equipment, create_time " +
            "FROM excel_equipment_usage WHERE id = #{id}")
    ExcelEquipmentUsage selectById(@Param("id") Long id);

    /**
     * 根据项目编号查询使用设备记录
     */
    @Select("SELECT id, file_id, project_no, use_equipment, create_time " +
            "FROM excel_equipment_usage WHERE project_no = #{projectNo}")
    List<ExcelEquipmentUsage> selectByProjectNo(@Param("projectNo") String projectNo);

    /**
     * 根据文件ID和项目编号查询使用设备记录
     */
    @Select("SELECT id, file_id, project_no, use_equipment, create_time " +
            "FROM excel_equipment_usage WHERE file_id = #{fileId} AND project_no = #{projectNo}")
    ExcelEquipmentUsage selectByFileAndProject(@Param("fileId") Long fileId,
                                               @Param("projectNo") String projectNo);

    /**
     * 根据文件ID查询使用设备记录
     */
    @Select("SELECT id, file_id, project_no, use_equipment, create_time " +
            "FROM excel_equipment_usage WHERE file_id = #{fileId}")
    List<ExcelEquipmentUsage> selectByFileId(@Param("fileId") Long fileId);

    /**
     * 更新使用设备字段（根据ID）
     */
    @Update("UPDATE excel_equipment_usage SET use_equipment = #{useEquipment} " +
            "WHERE id = #{id}")
    int updateUseEquipment(@Param("id") Long id,
                           @Param("useEquipment") String useEquipment);

    /**
     * 根据文件ID和项目编号更新使用设备
     */
    @Update("UPDATE excel_equipment_usage SET use_equipment = #{useEquipment} " +
            "WHERE file_id = #{fileId} AND project_no = #{projectNo}")
    int updateByFileAndProject(@Param("fileId") Long fileId,
                               @Param("projectNo") String projectNo,
                               @Param("useEquipment") String useEquipment);

    /**
     * 新增使用设备记录
     */
    @Insert("INSERT INTO excel_equipment_usage (file_id, project_no, use_equipment) " +
            "VALUES (#{fileId}, #{projectNo}, #{useEquipment})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ExcelEquipmentUsage equipmentUsage);

    /**
     * 根据ID更新使用设备记录（完整更新）
     * 新增方法：用于方案二的更新操作
     */
    @Update({
            "<script>",
            "UPDATE excel_equipment_usage",
            "<set>",
            "  <if test='useEquipment != null'>use_equipment = #{useEquipment},</if>",
            "  <if test='fileId != null'>file_id = #{fileId},</if>",
            "  <if test='projectNo != null'>project_no = #{projectNo},</if>",
            "</set>",
            "WHERE id = #{id}",
            "</script>"
    })
    int updateById(ExcelEquipmentUsage equipmentUsage);

    /**
     * 删除使用设备记录（根据ID）
     */
    @Delete("DELETE FROM excel_equipment_usage WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    /**
     * 根据文件ID和项目编号删除记录
     * 可选：用于清理重复数据或特定需求
     */
    @Delete("DELETE FROM excel_equipment_usage WHERE file_id = #{fileId} AND project_no = #{projectNo}")
    int deleteByFileAndProject(@Param("fileId") Long fileId, @Param("projectNo") String projectNo);
}