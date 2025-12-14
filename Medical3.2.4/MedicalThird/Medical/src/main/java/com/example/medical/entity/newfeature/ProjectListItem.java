package com.example.medical.entity.newfeature;

import lombok.Data;

@Data
public class ProjectListItem {
    private Long fileId;
    private String standardNo;
    private String standardName;
    private String projectNo;
    private String projectName;
}