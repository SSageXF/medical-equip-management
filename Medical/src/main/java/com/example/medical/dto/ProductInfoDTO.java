package com.example.medical.dto;

import lombok.Data;
import java.util.List;

@Data
public class ProductInfoDTO {
    private String requirementNo;           // 医疗器械产品技术要求编号
    private String name;                    // 产品名称
    private String modelSpecification;      // 产品型号/规格及其划分说明
    private List<String> standards;         // 适用标准数组
}