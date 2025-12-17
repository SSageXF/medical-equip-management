package com.example.medical.service.newfeature.impl;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.handler.RowWriteHandler;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteTableHolder;
import com.example.medical.dto.newfeature.InspectionExportDTO;
import com.example.medical.dto.newfeature.InspectionVerticalDTO;
import com.example.medical.entity.newfeature.InspectionExportRequest;
import com.example.medical.mapper.newfeature.InspectionExportMapper;
import com.example.medical.service.newfeature.InspectionExportService;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import jakarta.servlet.http.HttpServletResponse;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 检验项目导出服务（修复分隔行bug：将分隔行作为数据列表一部分）
 */
@Slf4j
@Service
public class InspectionExportServiceImpl implements InspectionExportService {

    @Autowired
    private InspectionExportMapper exportMapper;

    // 正则表达式：匹配"附录X"
    private static final Pattern APPENDIX_PATTERN = Pattern.compile("附录([A-Z])");

    // 固定字段名列表（对应8行）
    private static final List<String> FIELD_NAMES = Arrays.asList(
            "标准编号", "标准名称", "项目条款", "项目名称",
            "项目要求", "使用设备", "项目方法", "注意事项"
    );

    // 分隔行标记（用于识别需要设置橙色样式的行）
    private static final String SEPARATOR_FLAG = "__SEPARATOR__";


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void exportInspectionTable(InspectionExportRequest request, HttpServletResponse response) throws Exception {
        Long fileId = request.getFileId();
        List<String> projectNos = request.getProjectNos();
        log.info("开始导出纵向格式表格，fileId：{}，项目数：{}", fileId, projectNos.size());

        // 1. 查询原始数据
        List<InspectionExportDTO> originalList = exportMapper.selectExportBaseData(fileId, projectNos);
        if (CollectionUtils.isEmpty(originalList)) {
            throw new RuntimeException("未查询到项目数据，fileId：" + fileId);
        }

        // 2. 处理项目方法
        handleProjectMethod(originalList, fileId);

        // 3. 转换为“项目8行 + 分隔行”的纵向数据（核心修复：分隔行作为数据一部分）
        List<InspectionVerticalDTO> verticalList = convertToVerticalWithSeparator(originalList);

        // 4. 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("检验项目纵向导出_" + fileId, StandardCharsets.UTF_8.name())
                .replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=UTF-8''" + fileName + ".xlsx");

        // 5. 写入Excel（识别分隔行并设置样式）
        EasyExcel.write(response.getOutputStream(), InspectionVerticalDTO.class)
                .registerWriteHandler(new SeparatorStyleHandler())  // 识别分隔行并加橙色样式
                .sheet("检验项目表")
                .doWrite(verticalList);

        log.info("纵向表格导出完成，共{}个项目", originalList.size());
    }


    /**
     * 处理项目方法（提取附录并格式化）
     */
    private void handleProjectMethod(List<InspectionExportDTO> originalList, Long fileId) {
        for (InspectionExportDTO dto : originalList) {
            String requirement = dto.getProjectRequirement();
            if (!StringUtils.hasText(requirement)) {
                dto.setProjectMethod("");
                continue;
            }

            // 提取附录代码
            Matcher matcher = APPENDIX_PATTERN.matcher(requirement);
            Set<String> appendixCodes = new HashSet<>();
            while (matcher.find()) {
                appendixCodes.add(matcher.group(1));
            }

            if (!appendixCodes.isEmpty()) {
                List<String> contents = exportMapper.selectAppendixContents(fileId, new ArrayList<>(appendixCodes));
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
     * 转换为“每个项目8行 + 1行分隔行”的纵向数据（分隔行带特殊标记）
     */
    private List<InspectionVerticalDTO> convertToVerticalWithSeparator(List<InspectionExportDTO> originalList) {
        List<InspectionVerticalDTO> verticalList = new ArrayList<>();

        for (InspectionExportDTO original : originalList) {
            // 1. 添加当前项目的8行数据
            verticalList.add(new InspectionVerticalDTO(FIELD_NAMES.get(0), original.getStandardNo()));
            verticalList.add(new InspectionVerticalDTO(FIELD_NAMES.get(1), original.getStandardName()));
            verticalList.add(new InspectionVerticalDTO(FIELD_NAMES.get(2), original.getProjectNo()));
            verticalList.add(new InspectionVerticalDTO(FIELD_NAMES.get(3), original.getProjectName()));
            verticalList.add(new InspectionVerticalDTO(FIELD_NAMES.get(4), original.getProjectRequirement()));
            verticalList.add(new InspectionVerticalDTO(FIELD_NAMES.get(5), original.getUseEquipment()));
            verticalList.add(new InspectionVerticalDTO(FIELD_NAMES.get(6), original.getProjectMethod()));
            verticalList.add(new InspectionVerticalDTO(FIELD_NAMES.get(7), original.getNotes() != null ? original.getNotes() : ""));

            // 2. 添加分隔行（带特殊标记，后续识别并设置橙色样式）
            verticalList.add(new InspectionVerticalDTO(SEPARATOR_FLAG, ""));
        }

        // 移除最后一个多余的分隔行（避免末尾空分隔）
        if (!verticalList.isEmpty() && SEPARATOR_FLAG.equals(verticalList.get(verticalList.size() - 1).getFieldName())) {
            verticalList.remove(verticalList.size() - 1);
        }

        return verticalList;
    }


    /**
     * 分隔行样式处理器：识别特殊标记行，设置橙色背景+合并列
     */
    private static class SeparatorStyleHandler implements RowWriteHandler {
        @Override
        public void afterRowDispose(WriteSheetHolder writeSheetHolder, WriteTableHolder writeTableHolder,
                                    Row row, Integer relativeRowIndex, Boolean isHead) {
            // 跳过表头行
            if (isHead || relativeRowIndex == null) {
                return;
            }

            // 获取当前行的“字段名”单元格（第0列）
            Cell fieldNameCell = row.getCell(0);
            if (fieldNameCell == null) {
                return;
            }

            // 识别分隔行标记
            String fieldName = fieldNameCell.getStringCellValue();
            if (SEPARATOR_FLAG.equals(fieldName)) {
                Sheet sheet = writeSheetHolder.getSheet();
                Workbook workbook = sheet.getWorkbook();

                // 1. 设置分隔行高度
                row.setHeight((short) 300);

                // 2. 创建橙色背景样式
                CellStyle orangeStyle = workbook.createCellStyle();
                orangeStyle.setFillForegroundColor(IndexedColors.ORANGE.getIndex());
                orangeStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

                // 3. 给当前行的两列应用样式+清空内容
                for (int col = 0; col <= 1; col++) { // 仅处理前2列
                    Cell cell = row.getCell(col);
                    if (cell == null) {
                        cell = row.createCell(col);
                    }
                    cell.setCellStyle(orangeStyle);
                    cell.setCellValue(""); // 清空分隔行内容
                }

                // 4. 合并两列（第0列到第1列）
                sheet.addMergedRegion(new CellRangeAddress(
                        row.getRowNum(),  // 当前行号
                        row.getRowNum(),  // 结束行（同当前行）
                        0, 1             // 列范围：0到1（两列）
                ));
            }
        }
    }
}