package com.example.medical.service.newfeature;

import com.example.medical.entity.newfeature.InspectionExportRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 检验项目导出服务接口（直接下载版）
 */
public interface InspectionExportService {
    /**
     * 直接导出Excel并让浏览器下载
     */
    void exportInspectionTable(InspectionExportRequest request, HttpServletResponse response) throws Exception;
}