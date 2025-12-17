package com.example.medical.service.newfeature;

import com.example.medical.entity.newfeature.ProjectListItem;
import com.example.medical.entity.newfeature.SelectedProjectRequest;

import jakarta.servlet.http.HttpServletResponse;
import java.util.List;

public interface ProjectService {

    /**
     * 获取项目列表
     */
    List<ProjectListItem> getProjectList(Long fileId);

    /**
     * 导出选中项目
     */
    void exportSelectedProjects(List<SelectedProjectRequest> selectedProjects, HttpServletResponse response) throws Exception;
}