package com.example.medical.controller.newfeature;

import com.example.medical.entity.newfeature.InspectionExportRequest;
import com.example.medical.service.newfeature.InspectionExportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletResponse;

/**
 * 检验项目导出接口（直接下载版）
 */
@RestController
@RequestMapping("/newfeature/inspection/export")
public class InspectionExportController {

    private static final Logger log = LoggerFactory.getLogger(InspectionExportController.class);

    @Autowired
    private InspectionExportService exportService;

    /**
     * 直接导出Excel并下载
     */
    @PostMapping("/table")
    public void exportTable(
            @Validated @RequestBody InspectionExportRequest request,
            HttpServletResponse response) throws Exception {
        log.info("接收检验项目导出请求，fileId：{}，项目编号：{}", request.getFileId(), request.getProjectNos());
        exportService.exportInspectionTable(request, response);
    }
}