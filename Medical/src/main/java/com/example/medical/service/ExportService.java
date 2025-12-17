package com.example.medical.service;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.example.medical.dto.AppendixExportDTO;
import com.example.medical.dto.InspectionRequirementExportDTO;
import com.example.medical.dto.OtherRequirementExportDTO;
import com.example.medical.dto.TermDefinitionExportDTO;
import com.example.medical.entity.*;
import com.example.medical.mapper.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ExportService {

    @Autowired
    private ExcelStandardInfoMapper standardInfoMapper;

    @Autowired
    private ExcelForewordMapper forewordMapper;

    @Autowired
    private ExcelTermDefinitionMapper termDefinitionMapper;

    @Autowired
    private ExcelInspectionRequirementMapper inspectionRequirementMapper;

    @Autowired
    private ExcelOtherRequirementMapper otherRequirementMapper;

    @Autowired
    private ExcelAppendixMapper appendixMapper;

    /**
     * 导出 Excel 为二进制流
     * @param fileId 文件ID
     * @return ByteArrayOutputStream
     */
    public ByteArrayOutputStream exportByFileId(Long fileId) throws IOException {
        log.info("开始导出Excel，fileId: {}", fileId);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        try (ExcelWriter excelWriter = EasyExcel.write(outputStream).build()) {

            int sheetIndex = 0;

            // 类型1：Key-Value 形式（无表头行）
            sheetIndex = writeStandardInfoSheet(excelWriter, fileId, sheetIndex);
            sheetIndex = writeForewordSheet(excelWriter, fileId, sheetIndex);

            // 类型2：列表形式（有表头行）
            sheetIndex = writeTermDefinitionSheet(excelWriter, fileId, sheetIndex);
            sheetIndex = writeInspectionRequirementSheet(excelWriter, fileId, sheetIndex);
            sheetIndex = writeOtherRequirementSheet(excelWriter, fileId, sheetIndex);

            // 类型3：单文本形式（附录，需要特殊处理）
            sheetIndex = writeAppendixSheets(excelWriter, fileId, sheetIndex);

            excelWriter.finish();
        }

        log.info("Excel导出完成，fileId: {}", fileId);
        return outputStream;
    }

    /**
     * 导出标准信息 Sheet（Key-Value 形式，无表头行）
     */
    private int writeStandardInfoSheet(ExcelWriter excelWriter, Long fileId, int sheetIndex) {
        try {
            ExcelStandardInfo info = standardInfoMapper.selectByFileId(fileId);
            if (info == null) {
                log.warn("标准信息不存在，fileId: {}", fileId);
                return sheetIndex;
            }

            // 把数据库字段转换成 Key-Value 列表
            List<ExcelStandardInfo> dataList = new ArrayList<>();
            dataList.add(createKeyValueRow("标准编号", info.getStandardNo()));
            dataList.add(createKeyValueRow("标准名称", info.getStandardName()));
            dataList.add(createKeyValueRow("英文名称", info.getEnglishName()));
            dataList.add(createKeyValueRow("国际标准引用型式", info.getIsoStandardRef()));
            dataList.add(createKeyValueRow("发布日期", info.getPublishDate()));
            dataList.add(createKeyValueRow("实施日期", info.getImplementDate()));

            WriteSheet sheet = EasyExcel.writerSheet(sheetIndex, "标准信息")
                    .head(ExcelStandardInfo.class)
                    .needHead(false)  // 不写表头行（对应导入时的 headRowNumber(0)）
                    .build();

            excelWriter.write(dataList, sheet);
            log.info("标准信息Sheet导出完成，共 {} 行", dataList.size());

            return sheetIndex + 1;
        } catch (Exception e) {
            log.error("导出标准信息Sheet失败", e);
            return sheetIndex;
        }
    }

    /**
     * 导出前言 Sheet（Key-Value 形式，无表头行）
     */
    private int writeForewordSheet(ExcelWriter excelWriter, Long fileId, int sheetIndex) {
        try {
            ExcelForeword foreword = forewordMapper.selectByFileId(fileId);
            if (foreword == null) {
                log.warn("前言信息不存在，fileId: {}", fileId);
                return sheetIndex;
            }

            // 把数据库的多个字段转换成 Key-Value 列表（复用 ExcelStandardInfo 的 Key-Value 结构）
            List<ExcelStandardInfo> dataList = new ArrayList<>();

            if (foreword.getForewordContent() != null && !foreword.getForewordContent().trim().isEmpty()) {
                dataList.add(createKeyValueRow("前言", foreword.getForewordContent()));
            }
            if (foreword.getIntroduction() != null && !foreword.getIntroduction().trim().isEmpty()) {
                dataList.add(createKeyValueRow("引言", foreword.getIntroduction()));
            }
            if (foreword.getScopeContent() != null && !foreword.getScopeContent().trim().isEmpty()) {
                dataList.add(createKeyValueRow("范围", foreword.getScopeContent()));
            }
            if (foreword.getNormativeReferences() != null && !foreword.getNormativeReferences().trim().isEmpty()) {
                dataList.add(createKeyValueRow("规范性引用文件", foreword.getNormativeReferences()));
            }
            if (foreword.getNamingContent() != null && !foreword.getNamingContent().trim().isEmpty()) {
                dataList.add(createKeyValueRow("命名", foreword.getNamingContent()));
            }

            if (dataList.isEmpty()) {
                log.warn("前言内容为空，fileId: {}", fileId);
                return sheetIndex;
            }

            WriteSheet sheet = EasyExcel.writerSheet(sheetIndex, "前言")
                    .head(ExcelStandardInfo.class)
                    .needHead(false)  // 不写表头行
                    .build();

            excelWriter.write(dataList, sheet);
            log.info("前言Sheet导出完成，共 {} 行", dataList.size());

            return sheetIndex + 1;
        } catch (Exception e) {
            log.error("导出前言Sheet失败", e);
            return sheetIndex;
        }
    }

    /**
     * 导出术语和定义 Sheet（列表形式，有表头行）
     */
    private int writeTermDefinitionSheet(ExcelWriter excelWriter, Long fileId, int sheetIndex) {
        try {
            List<ExcelTermDefinition> termList = termDefinitionMapper.selectByFileId(fileId);
            if (termList == null || termList.isEmpty()) {
                log.warn("术语和定义数据为空，fileId: {}", fileId);
                return sheetIndex;
            }

            // 转换为导出 DTO（只包含三个主要字段）
            List<TermDefinitionExportDTO> dtoList = convertToTermDefinitionDTO(termList);

            WriteSheet sheet = EasyExcel.writerSheet(sheetIndex, "术语和定义")
                    .head(TermDefinitionExportDTO.class)  // 使用导出 DTO 类作为表头
                    .needHead(true)  // 写表头行（对应导入时默认有表头）
                    .build();

            excelWriter.write(dtoList, sheet);
            log.info("术语和定义Sheet导出完成，共 {} 条", dtoList.size());

            return sheetIndex + 1;
        } catch (Exception e) {
            log.error("导出术语和定义Sheet失败", e);
            return sheetIndex;
        }
    }

    /**
     * 导出检验要求 Sheet（列表形式，有表头行）
     */
    private int writeInspectionRequirementSheet(ExcelWriter excelWriter, Long fileId, int sheetIndex) {
        try {
            List<ExcelInspectionRequirement> requirementList = inspectionRequirementMapper.selectByFileId(fileId);
            if (requirementList == null || requirementList.isEmpty()) {
                log.warn("检验要求数据为空，fileId: {}", fileId);
                return sheetIndex;
            }

            // 转换为导出 DTO（只包含三个主要字段）
            List<InspectionRequirementExportDTO> dtoList = convertToInspectionRequirementDTO(requirementList);

            WriteSheet sheet = EasyExcel.writerSheet(sheetIndex, "检验要求")
                    .head(InspectionRequirementExportDTO.class)  // 使用导出 DTO 类作为表头
                    .needHead(true)
                    .build();

            excelWriter.write(dtoList, sheet);
            log.info("检验要求Sheet导出完成，共 {} 条", dtoList.size());

            return sheetIndex + 1;
        } catch (Exception e) {
            log.error("导出检验要求Sheet失败", e);
            return sheetIndex;
        }
    }

    /**
     * 导出其他要求 Sheet（列表形式，有表头行）
     */
    private int writeOtherRequirementSheet(ExcelWriter excelWriter, Long fileId, int sheetIndex) {
        try {
            List<ExcelOtherRequirement> requirementList = otherRequirementMapper.selectByFileId(fileId);
            if (requirementList == null || requirementList.isEmpty()) {
                log.warn("其他要求数据为空，fileId: {}", fileId);
                return sheetIndex;
            }

            // 转换为导出 DTO（只包含三个主要字段）
            List<OtherRequirementExportDTO> dtoList = convertToOtherRequirementDTO(requirementList);

            WriteSheet sheet = EasyExcel.writerSheet(sheetIndex, "其他要求")
                    .head(OtherRequirementExportDTO.class)  // 使用导出 DTO 类作为表头
                    .needHead(true)
                    .build();

            excelWriter.write(dtoList, sheet);
            log.info("其他要求Sheet导出完成，共 {} 条", dtoList.size());

            return sheetIndex + 1;
        } catch (Exception e) {
            log.error("导出其他要求Sheet失败", e);
            return sheetIndex;
        }
    }

    /**
     * 导出附录 Sheets（单文本形式，每个附录一个Sheet，内容在A1单元格）
     */
    private int writeAppendixSheets(ExcelWriter excelWriter, Long fileId, int sheetIndex) {
        try {
            List<ExcelAppendix> appendixList = appendixMapper.selectByFileId(fileId);
            if (appendixList == null || appendixList.isEmpty()) {
                log.warn("附录数据为空，fileId: {}", fileId);
                return sheetIndex;
            }

            // 按 appendixCode 排序
            appendixList.sort(Comparator.comparing(ExcelAppendix::getAppendixCode));

            // 每个附录创建一个Sheet，内容在A1单元格
            for (ExcelAppendix appendix : appendixList) {
                if (appendix.getAppendixContent() == null || appendix.getAppendixContent().trim().isEmpty()) {
                    log.warn("附录 {} 内容为空，跳过", appendix.getAppendixName());
                    continue;
                }

                // 创建一个只有一行的数据，A列是内容（对应导入时只读A1单元格）
                List<AppendixExportDTO> dataList = new ArrayList<>();
                AppendixExportDTO dto = new AppendixExportDTO();
                dto.setContent(appendix.getAppendixContent());
                dataList.add(dto);

                // 使用 AppendixExportDTO 的 @ExcelProperty 注解，不写表头行
                WriteSheet sheet = EasyExcel.writerSheet(sheetIndex, appendix.getAppendixName())
                        .head(AppendixExportDTO.class)
                        .needHead(false)  // 不写表头行（对应导入时的 headRowNumber(0)）
                        .build();

                excelWriter.write(dataList, sheet);
                log.info("附录 {} Sheet导出完成，内容长度: {} 字符", 
                        appendix.getAppendixName(), appendix.getAppendixContent().length());

                sheetIndex++;
            }

            return sheetIndex;
        } catch (Exception e) {
            log.error("导出附录Sheets失败", e);
            return sheetIndex;
        }
    }

    /**
     * 创建 Key-Value 行（用于标准信息和前言）
     */
    private ExcelStandardInfo createKeyValueRow(String fieldName, String fieldValue) {
        ExcelStandardInfo row = new ExcelStandardInfo();
        row.setFieldName(fieldName);
        row.setFieldValue(fieldValue != null ? fieldValue : "");
        return row;
    }

    /**
     * 将术语和定义实体列表转换为导出 DTO 列表
     */
    private List<TermDefinitionExportDTO> convertToTermDefinitionDTO(List<ExcelTermDefinition> entityList) {
        return entityList.stream()
                .map(entity -> {
                    TermDefinitionExportDTO dto = new TermDefinitionExportDTO();
                    dto.setTermNo(entity.getTermNo());
                    dto.setTermName(entity.getTermName());
                    dto.setDefinition(entity.getDefinition());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    /**
     * 将检验要求实体列表转换为导出 DTO 列表
     */
    private List<InspectionRequirementExportDTO> convertToInspectionRequirementDTO(List<ExcelInspectionRequirement> entityList) {
        return entityList.stream()
                .map(entity -> {
                    InspectionRequirementExportDTO dto = new InspectionRequirementExportDTO();
                    dto.setProjectNo(entity.getProjectNo());
                    dto.setProjectName(entity.getProjectName());
                    dto.setProjectRequirement(entity.getProjectRequirement());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    /**
     * 将其他要求实体列表转换为导出 DTO 列表
     */
    private List<OtherRequirementExportDTO> convertToOtherRequirementDTO(List<ExcelOtherRequirement> entityList) {
        return entityList.stream()
                .map(entity -> {
                    OtherRequirementExportDTO dto = new OtherRequirementExportDTO();
                    dto.setProjectNo(entity.getProjectNo());
                    dto.setProjectName(entity.getProjectName());
                    dto.setProjectRequirement(entity.getProjectRequirement());
                    return dto;
                })
                .collect(Collectors.toList());
    }
}

