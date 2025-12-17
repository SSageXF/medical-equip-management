package com.example.medical.dto;

import lombok.Data;
import java.util.List;

@Data
public class TechnicalRequirementRequestDTO {
    private ProductInfoDTO productInfo;                            // 产品信息
    private List<TechnicalRequirementItemDTO> performanceIndicators; // 性能指标数组
    private List<TechnicalRequirementItemDTO> testMethods;         // 检验方法数组
    private List<TechnicalRequirementItemDTO> terms;               // 术语数组
    private List<TechnicalRequirementItemDTO> appendixes;          // 附录数组
}