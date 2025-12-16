package com.example.medical.dto;

import lombok.Data;

@Data
public class TechnicalRequirementItemDTO {
    private String title;                   // 指标标题
    private String content;                 // 指标内容
    private Integer headingLevel;           // 标题级别 (1/2/3)
}