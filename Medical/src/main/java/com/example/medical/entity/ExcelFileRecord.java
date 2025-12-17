package com.example.medical.entity;

import lombok.Data;
import java.util.Date;

@Data
public class ExcelFileRecord {
    private Long id;
    private String originalFileName;
    private String storedFileName;
    private String filePath;
    private Long fileSize;
    private String fileType;
    private Long uploaderId;
    private Integer status;  // 1=处理中，2=处理完成，3=处理失败
    private String remark;
    private Date uploadTime;
    private Date updateTime;

    // 状态常量
    public static final int STATUS_PROCESSING = 1;
    public static final int STATUS_COMPLETED = 2;
    public static final int STATUS_FAILED = 3;
}