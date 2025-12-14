// medical/entity/newfeature/SelectedProjectRequest.java
package com.example.medical.entity.newfeature;

import lombok.Data;

import jakarta.validation.constraints.NotNull;

@Data
public class SelectedProjectRequest {
    @NotNull(message = "fileId不能为空")
    private Long fileId;

    // 将projectNo改为fieldName
    @NotNull(message = "fieldName不能为空")
    private String fieldName;
}