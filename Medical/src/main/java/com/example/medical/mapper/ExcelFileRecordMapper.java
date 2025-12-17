package com.example.medical.mapper;

import com.example.medical.entity.ExcelFileRecord;
import org.apache.ibatis.annotations.*;

@Mapper
public interface ExcelFileRecordMapper {

    @Insert("INSERT INTO excel_file_record " +
            "(original_file_name, stored_file_name, file_path, file_size, file_type, " +
            "uploader_id, status, remark, md5) " + // 新增md5字段
            "VALUES " +
            "(#{originalFileName}, #{storedFileName}, #{filePath}, #{fileSize}, #{fileType}, " +
            "#{uploaderId}, #{status}, #{remark}, #{md5})") // 新增md5参数
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ExcelFileRecord record);

    @Update("UPDATE excel_file_record SET " +
            "status = #{status}, remark = #{remark}, update_time = NOW() " +
            "WHERE id = #{id}")
    int updateStatus(@Param("id") Long id,
                     @Param("status") Integer status,
                     @Param("remark") String remark);

    @Select("SELECT * FROM excel_file_record WHERE id = #{id}")
    ExcelFileRecord selectById(@Param("id") Long id);

    @Select("SELECT * FROM excel_file_record WHERE stored_file_name = #{storedFileName}")
    ExcelFileRecord selectByStoredFileName(@Param("storedFileName") String storedFileName);

    /**
     * 根据主表ID删除文件记录
     * 注意：子表均通过外键 ON DELETE CASCADE 关联到 excel_file_record，
     * 因此删除父表记录时，所有关联的子表记录会自动删除。
     */
    @Delete("DELETE FROM excel_file_record WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
    @Select("SELECT COUNT(*) FROM excel_file_record WHERE md5 = #{md5}")
    int countByMd5(@Param("md5") String md5);
}