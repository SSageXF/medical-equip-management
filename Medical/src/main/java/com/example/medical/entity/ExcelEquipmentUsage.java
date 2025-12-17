package com.example.medical.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ExcelEquipmentUsage {
    /**
     * 主键ID
     */
    private Long id;

    /**
     * 关联父表ID
     */
    private Long fileId;

    /**
     * 关联检验项目编号
     */
    private String projectNo;

    /**
     * 使用设备
     */
    private String useEquipment;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}