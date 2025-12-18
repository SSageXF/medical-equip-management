// medical/service/newfeature/impl/ProjectServiceImpl.java
package com.example.medical.service.newfeature.impl;

import com.example.medical.dto.newfeature.ExportProjectDTO;
import com.example.medical.entity.newfeature.ProjectListItem;
import com.example.medical.entity.newfeature.SelectedProjectRequest;
import com.example.medical.mapper.newfeature.ProjectMapper;
import com.example.medical.mapper.newfeature.InspectionExportMapper;
import com.example.medical.service.newfeature.ProjectService;
import com.alibaba.excel.EasyExcel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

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

    // 新增：注入InspectionExportMapper用于查询试验方法
    @Autowired
    private InspectionExportMapper inspectionExportMapper;

    @Override
    public List<ProjectListItem> getProjectList(Long fileId) {
        return projectMapper.selectProjectList(fileId);
    }

    @Override
    public void exportSelectedProjects(List<SelectedProjectRequest> selectedProjects, HttpServletResponse response) throws Exception {
        log.info("开始导出选中项目");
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
        log.info("需要导出的字段: {}", fieldNames);

        // 提取所有fileId（用于项目方法/附录查询）
        Set<Long> fileIds = uniqueSelectedProjects.stream()
                .map(SelectedProjectRequest::getFileId)
                .collect(Collectors.toSet());
        log.info("涉及的fileIds: {}", fileIds);

        // 查询导出数据
        List<ExportProjectDTO> exportData = projectMapper.selectExportProjectsByFields(uniqueSelectedProjects, new ArrayList<>(fieldNames));
        if (CollectionUtils.isEmpty(exportData)) {
            throw new IllegalArgumentException("无有效项目可导出");
        }
        log.info("查询到导出数据: {}", exportData.size());

        // 处理项目方法（优先试验方法表，再处理附录内容）
        if (fieldNames.contains("项目方法")) {
            handleProjectMethod(exportData, fileIds);
        }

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
     * 处理项目方法（优先从试验方法表获取，否则提取附录并格式化）
     */
    private void handleProjectMethod(List<ExportProjectDTO> exportData, Set<Long> fileIds) {
        // 正则表达式匹配附录（如"附录A"、"附录 B"等）
        Pattern appendixPattern = Pattern.compile("附录\\s*([A-Za-z])");

        for (ExportProjectDTO dto : exportData) {
            String originalProjectNo = dto.getProjectNo();
            Long fileId = dto.getFileId();

            if (fileId == null || StringUtils.isEmpty(originalProjectNo)) {
                dto.setProjectMethod("");
                continue;
            }

            // 1. 转换项目编号：第一个数字加1
            String convertedProjectNo = incrementFirstNumber(originalProjectNo);
            log.debug("原项目编号: {}, 转换后试验方法表编号: {}", originalProjectNo, convertedProjectNo);

            // 2. 优先从试验方法表查询转换后的项目编号
            String testMethod = inspectionExportMapper.selectTestMethod(fileId, convertedProjectNo);
            if (StringUtils.hasText(testMethod)) {
                dto.setProjectMethod(testMethod);
                continue;
            }

            // 3. 试验方法表中没有时，使用原有的附录解析逻辑
            String requirement = dto.getProjectRequirement();
            if (!StringUtils.hasText(requirement)) {
                dto.setProjectMethod("");
                continue;
            }

            // 附录解析逻辑
            Matcher matcher = appendixPattern.matcher(requirement);
            Set<String> appendixCodes = new HashSet<>();
            while (matcher.find()) {
                appendixCodes.add(matcher.group(1));
            }

            if (!appendixCodes.isEmpty()) {
                List<String> contents = new ArrayList<>();
                for (String code : appendixCodes) {
                    String content = projectMapper.selectAppendixContent(fileId, code);
                    if (content != null) {
                        contents.add(content);
                    }
                }

                StringBuilder method = new StringBuilder();
                List<String> codeList = new ArrayList<>(appendixCodes);
                for (int i = 0; i < codeList.size(); i++) {
                    method.append("附录").append(codeList.get(i)).append("全文：")
                            .append(contents.get(i).replaceAll("\\r|\\n", " "));
                    if (i < codeList.size() - 1) {
                        method.append("; ");
                    }
                }
                dto.setProjectMethod(method.toString());
            } else {
                dto.setProjectMethod("无附录参考");
            }
        }
    }

    /**
     * 将项目编号中第一个数字加1
     * 例如：4.1.1 -> 5.1.1, 3 -> 4, 6.2 -> 7.2
     */
    private String incrementFirstNumber(String projectNo) {
        // 匹配以数字开头的字符串，捕获第一个数字部分
        Pattern pattern = Pattern.compile("^(\\d+)(.*)");
        Matcher matcher = pattern.matcher(projectNo);

        if (matcher.matches()) {
            try {
                // 提取第一个数字并加1
                String firstNumStr = matcher.group(1);
                String restPart = matcher.group(2);
                int firstNum = Integer.parseInt(firstNumStr);
                return (firstNum + 1) + restPart;
            } catch (NumberFormatException e) {
                // 数字格式异常时返回原编号
                log.warn("项目编号{}的第一个数字转换失败", projectNo, e);
                return projectNo;
            }
        }
        // 非数字开头的编号不处理
        return projectNo;
    }
}