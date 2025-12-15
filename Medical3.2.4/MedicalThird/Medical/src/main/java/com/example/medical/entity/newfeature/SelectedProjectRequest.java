// medical/entity/newfeature/SelectedProjectRequest.java
package com.example.medical.entity.newfeature;

import lombok.Data;

import jakarta.validation.constraints.NotNull;

@Data
public class SelectedProjectRequest {
    @NotNull(message = "fileId不能为空")
    private Long fileId;

    @NotNull(message = "projectNo不能为空")
    private String projectNo;

    @NotNull(message = "fieldName不能为空")
    private String fieldName;
}