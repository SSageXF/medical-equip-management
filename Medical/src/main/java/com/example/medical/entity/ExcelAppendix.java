package com.example.medical.entity;

import lombok.Data;
import java.util.Date;

@Data
public class ExcelAppendix {
    private Long id;
    private Long fileId;
    private String appendixCode;      // 附录代码：A, B, C...
    private String appendixName;      // 附录名称：附录A
    private String appendixTitle;     // 附录标题
    private String appendixContent;   // 附录内容
    private String appendixType;      // 附录类型：normative=规范性，informative=资料性
    private Date createTime;
    private Integer sortOrder;
}