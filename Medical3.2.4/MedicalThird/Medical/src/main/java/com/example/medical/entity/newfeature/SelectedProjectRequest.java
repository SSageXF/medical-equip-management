// medical/entity/newfeature/SelectedProjectRequest.java
package com.example.medical.entity.newfeature;

import lombok.Data;


@Data
public class SelectedProjectRequest {

    private Long fileId;

    // 将projectNo改为fieldName

    private String fieldName;
}