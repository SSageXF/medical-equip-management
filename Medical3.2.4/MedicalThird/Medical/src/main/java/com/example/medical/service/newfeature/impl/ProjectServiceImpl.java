// medical/service/newfeature/impl/ProjectServiceImpl.java
package com.example.medical.service.newfeature.impl;

import com.example.medical.dto.newfeature.ExportProjectDTO;
import com.example.medical.entity.newfeature.ProjectListItem;
import com.example.medical.entity.newfeature.SelectedProjectRequest;
import com.example.medical.mapper.newfeature.ProjectMapper;
import com.example.medical.service.newfeature.ProjectService;
import com.alibaba.excel.EasyExcel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import jakarta.servlet.http.HttpServletResponse;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ProjectServiceImpl implements ProjectService {

    @Autowired
    private ProjectMapper projectMapper;

    @Override
    public List<ProjectListItem> getProjectList(Long fileId) {
        return projectMapper.selectProjectList(fileId);
    }

    @Override
    public void exportSelectedProjects(List<SelectedProjectRequest> selectedProjects, HttpServletResponse response) throws Exception {
        System.out.println("1111");
        if (CollectionUtils.isEmpty(selectedProjects)) {
            throw new IllegalArgumentException("请至少选择一个项目");
        }

        // 去重：前端会按(项目 x 字段)展开，后端导出应按(项目)去重
        List<SelectedProjectRequest> uniqueSelectedProjects = new ArrayList<>(
                selectedProjects.stream()
                        .filter(Objects::nonNull)
                        .filter(p -> p.getFileId() != null && !ObjectUtils.isEmpty(p.getProjectNo()))
                        .collect(Collectors.toMap(
                                p -> p.getFileId() + "_" + p.getProjectNo(),
                                p -> p,
                                (a, b) -> a,
                                LinkedHashMap::new
                        ))
                        .values()
        );

        if (CollectionUtils.isEmpty(uniqueSelectedProjects)) {
            throw new IllegalArgumentException("所选项目缺少fileId或projectNo");
        }

        // 提取所有需要导出的字段
        Set<String> fieldNames = selectedProjects.stream()
                .map(SelectedProjectRequest::getFieldName)
                .collect(Collectors.toSet());
        System.out.println("filedNames = " + fieldNames);

        // 提取所有fileId（用于项目方法/附录查询）
        Set<Long> fileIds = uniqueSelectedProjects.stream()
                .map(SelectedProjectRequest::getFileId)
                .collect(Collectors.toSet());
        System.out.println("fileIds = " + fileIds);
        // 查询导出数据
        List<ExportProjectDTO> exportData = projectMapper.selectExportProjectsByFields(uniqueSelectedProjects, new ArrayList<>(fieldNames));
        if (CollectionUtils.isEmpty(exportData)) {
            throw new IllegalArgumentException("无有效项目可导出");
        }
        System.out.println("exportData = " + exportData);
        // 处理项目方法（附录内容）- 只有当需要项目方法字段时才处理
        if (fieldNames.contains("项目方法")) {
            handleProjectMethod(exportData, fileIds);
        }
        System.out.println("22222222");
        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("选中项目导出", "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=UTF-8''" + fileName + ".xlsx");

        // 写入Excel，只导出选中的字段
        EasyExcel.write(response.getOutputStream(), ExportProjectDTO.class)
                .includeColumnFiledNames(convertFieldNames(fieldNames)) // 只导出指定字段
                .sheet("项目数据")
                .doWrite(exportData);
    }

    /**
     * 转换前端字段名到DTO属性名
     */
    private Set<String> convertFieldNames(Set<String> fieldNames) {
        Map<String, String> fieldMapping = new HashMap<>();
        fieldMapping.put("项目编号", "projectNo");
        fieldMapping.put("项目名称", "projectName");
        fieldMapping.put("项目要求", "projectRequirement");
        fieldMapping.put("使用设备", "useEquipment");
        fieldMapping.put("项目方法", "projectMethod");
        fieldMapping.put("标准编号", "standardNo");
        fieldMapping.put("标准名称", "standardName");

        return fieldNames.stream()
                .map(fieldMapping::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    /**
     * 处理项目方法，提取附录内容
     */
    private void handleProjectMethod(List<ExportProjectDTO> exportData, Set<Long> fileIds) {
        // 提取所有需要查询的附录信息
        Map<Long, Set<String>> appendixMap = new HashMap<>();

        // 正则表达式匹配附录（如"附录A"、"附录 B"等）
        Pattern pattern = Pattern.compile("附录\\s*([A-Za-z])");

        for (ExportProjectDTO dto : exportData) {
            String projectRequirement = dto.getProjectRequirement();
            if (projectRequirement != null && !projectRequirement.isEmpty()) {
                Matcher matcher = pattern.matcher(projectRequirement);
                while (matcher.find()) {
                    String appendixCode = matcher.group(1);
                    // 使用DTO中的fileId
                    if (dto.getFileId() != null) {
                        appendixMap.computeIfAbsent(dto.getFileId(), k -> new HashSet<>()).add(appendixCode);
                    }
                }
            }
        }

        // 批量查询附录内容并设置到DTO中
        Map<String, String> appendixContentMap = new HashMap<>();
        for (Map.Entry<Long, Set<String>> entry : appendixMap.entrySet()) {
            Long fileId = entry.getKey();
            for (String code : entry.getValue()) {
                String content = projectMapper.selectAppendixContent(fileId, code);
                appendixContentMap.put(fileId + "_" + code, content);
            }
        }

        // 设置项目方法
        for (ExportProjectDTO dto : exportData) {
            String projectRequirement = dto.getProjectRequirement();
            if (projectRequirement != null && !projectRequirement.isEmpty() && dto.getFileId() != null) {
                Matcher matcher = pattern.matcher(projectRequirement);
                if (matcher.find()) {
                    String appendixCode = matcher.group(1);
                    dto.setProjectMethod(appendixContentMap.getOrDefault(dto.getFileId() + "_" + appendixCode, ""));
                }
            }
        }
    }
}