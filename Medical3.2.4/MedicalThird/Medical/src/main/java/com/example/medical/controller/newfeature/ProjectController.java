package com.example.medical.controller.newfeature;

import com.example.medical.entity.newfeature.ProjectListItem;
import com.example.medical.entity.newfeature.SelectedProjectRequest;
import com.example.medical.service.newfeature.ProjectService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import java.util.List;

@RestController
@RequestMapping("/excel")
public class ProjectController {

    private static final Logger log = LoggerFactory.getLogger(ProjectController.class); // 新增日志对象

    @Autowired
    private ProjectService projectService;

    /**
     * 获取项目列表接口
     */
    @GetMapping("/project/list")
    public ResponseEntity<List<ProjectListItem>> getProjectList(@RequestParam(required = false) Long fileId) {
        try {
            List<ProjectListItem> projectList = projectService.getProjectList(fileId);
            return ResponseEntity.ok(projectList);
        } catch (Exception e) {
            // 新增：打印异常堆栈，便于定位错误
            log.error("获取项目列表失败，fileId={}", fileId, e);
            return ResponseEntity.status(500).body(null);
        }
    }

    // 导出接口代码保持不变...
    @PostMapping("/export/selected")
    public void exportSelectedProjects(@RequestBody List<SelectedProjectRequest> selectedProjects,
                                       HttpServletResponse response) throws Exception {
        projectService.exportSelectedProjects(selectedProjects, response);
    }
}