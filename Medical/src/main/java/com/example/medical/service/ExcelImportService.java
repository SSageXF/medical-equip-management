package com.example.medical.service;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelReader;
import com.alibaba.excel.read.metadata.ReadSheet;
import com.example.medical.dto.ExcelImportResult;
import com.example.medical.entity.*;
import com.example.medical.listener.*;
import com.example.medical.mapper.*;
import com.example.medical.utils.FileUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class ExcelImportService {

    @Value("${file.upload.path:./uploads}")
    private String uploadPath;

    @Autowired
    private ExcelFileRecordMapper fileRecordMapper;

    @Autowired
    private ExcelStandardInfoMapper standardInfoMapper;

    @Autowired
    private ExcelTermDefinitionMapper termDefinitionMapper;

    @Autowired
    private ExcelInspectionRequirementMapper inspectionRequirementMapper;

    @Autowired
    private ExcelOtherRequirementMapper otherRequirementMapper;

    @Autowired
    private ExcelAppendixMapper appendixMapper;

    @Autowired
    private ExcelForewordMapper forewordMapper;

    @Autowired
    private ExcelTestMethodMapper testMethodMapper;
    private boolean checkMd5Exists(String md5) {
        if (md5 == null || md5.isEmpty()) {
            return false;
        }
        // 假设ExcelFileRecordMapper中有查询MD5是否存在的方法
        int count = fileRecordMapper.countByMd5(md5);
        return count > 0;
    }
    /**
     * 导入Excel文件
     */
    @Transactional(rollbackFor = Exception.class)
    public ExcelImportResult importExcelFile(MultipartFile file, Long uploaderId) {
        ExcelImportResult result = new ExcelImportResult();
        ExcelFileRecord fileRecord = new ExcelFileRecord();
        File tempFile = null;

        try {
            // 1. 验证文件
            if (!FileUtils.isExcelFile(file)) {
                result.setSuccess(false);
                result.setMessage("文件格式不正确，请上传Excel文件");
                return result;
            }
            String md5 = FileUtils.calculateFileMd5(file.getInputStream());
            fileRecord.setMd5(md5);
            if (checkMd5Exists(md5)) {
                result.setSuccess(false);
                result.setMessage("文件已存在，无需重复导入");
                return result;
            }

            // 2. 保存文件记录
            String storedFilePath = FileUtils.saveUploadFile(file, uploadPath);

            fileRecord.setOriginalFileName(file.getOriginalFilename());
            fileRecord.setStoredFileName(new File(storedFilePath).getName());
            fileRecord.setFilePath(storedFilePath);
            fileRecord.setFileSize(file.getSize());
            fileRecord.setFileType(file.getContentType());
            fileRecord.setUploaderId(uploaderId);
            fileRecord.setStatus(ExcelFileRecord.STATUS_PROCESSING);
            fileRecord.setRemark("开始处理");

            fileRecordMapper.insert(fileRecord);
            log.info("文件记录创建成功，ID: {}", fileRecord.getId());

            // 3. 创建临时文件用于EasyExcel读取
            tempFile = File.createTempFile("excel_", ".xlsx");
            file.transferTo(tempFile);
            log.info("创建临时文件: {}", tempFile.getAbsolutePath());

            // 4. 读取Excel内容
            try (ExcelReader excelReader = EasyExcel.read(tempFile).build()) {
                // 获取sheet列表
                List<ReadSheet> sheets = excelReader.excelExecutor().sheetList();
                log.info("Excel文件包含 {} 个sheet", sheets.size());

                for (ReadSheet sheet : sheets) {
                    String sheetName = sheet.getSheetName();
                    log.info("开始处理Sheet: {}", sheetName);

                    // 使用switch处理不同类型的sheet
                    switch (sheetName) {
                        case "标准信息":
                            importStandardInfo(fileRecord.getId(), sheetName, tempFile, result);
                            break;
                        case "前言":
                            importForeword(fileRecord.getId(), sheetName, tempFile, result);
                            break;
                        case "术语和定义":
                            importTermDefinition(fileRecord.getId(), sheetName, tempFile, result);
                            break;
                        case "检验要求":
                            importInspectionRequirement(fileRecord.getId(), sheetName, tempFile, result);
                            break;
                        case "试验方法":
                            importTestMethod(fileRecord.getId(), sheetName, tempFile, result);
                            break;
                        case "其他要求":
                            importOtherRequirement(fileRecord.getId(), sheetName, tempFile, result);
                            break;
                        case "附录A":
                        case "附录B":
                        case "附录C":
                        case "附录D":
                        case "附录E":
                        case "附录F":
                        case "附录G":
                        case "附录H":
                            importAppendix(fileRecord.getId(), sheetName, tempFile, result);
                            break;
                        default:
                            // 处理其他附录（如附录1、附录2等）
                            if (sheetName.startsWith("附录")) {
                                importAppendix(fileRecord.getId(), sheetName, tempFile, result);
                            } else {
                                log.warn("跳过未识别的sheet: {}", sheetName);
                            }
                            break;
                    }
                }
            }

            // 5. 更新文件状态
            fileRecord.setStatus(ExcelFileRecord.STATUS_COMPLETED);
            fileRecord.setRemark("处理完成，共导入" + result.getTotalCount() + "条数据");
            fileRecordMapper.updateStatus(fileRecord.getId(), fileRecord.getStatus(), fileRecord.getRemark());

            result.setSuccess(true);
            result.setMessage("Excel导入成功");
            result.setFileId(fileRecord.getId());

            // 设置标准信息
            ExcelStandardInfo standardInfo = standardInfoMapper.selectByFileId(fileRecord.getId());
            if (standardInfo != null) {
                result.setStandardNo(standardInfo.getStandardNo());
                result.setStandardName(standardInfo.getStandardName());
            }

            log.info("Excel导入完成，文件ID: {}，导入{}条数据",
                    fileRecord.getId(), result.getTotalCount());

        } catch (Exception e) {
            log.error("Excel导入失败", e);

            // 更新文件状态为失败
            if (fileRecord.getId() != null) {
                fileRecordMapper.updateStatus(fileRecord.getId(),
                        ExcelFileRecord.STATUS_FAILED,
                        "导入失败: " + e.getMessage());
            }

            result.setSuccess(false);
            result.setMessage("导入失败: " + e.getMessage());
        } finally {
            // 清理临时文件
            if (tempFile != null && tempFile.exists()) {
                boolean deleted = tempFile.delete();
                if (deleted) {
                    log.info("临时文件已删除: {}", tempFile.getAbsolutePath());
                } else {
                    log.warn("临时文件删除失败: {}", tempFile.getAbsolutePath());
                }
            }
        }

        return result;
    }

    /**
     * 导入标准信息
     */
    private void importStandardInfo(Long fileId, String sheetName,
                                    File tempFile, ExcelImportResult result) {
        try {
            log.info("开始导入标准信息，fileId: {}, sheet: {}", fileId, sheetName);

            // 先删除可能存在的旧数据
            standardInfoMapper.deleteByFileId(fileId);

            StandardInfoListener listener = new StandardInfoListener(standardInfoMapper, fileId);

            // 关键配置：没有表头行，从第1行开始读取
            EasyExcel.read(tempFile)
                    .sheet(sheetName)
                    .head(ExcelStandardInfo.class)  // 指定读取类型
                    .headRowNumber(0)  // 没有表头行，从第1行开始读数据
                    .registerReadListener(listener)
                    .doRead();

            // 验证是否成功插入
            ExcelStandardInfo standardInfo = standardInfoMapper.selectByFileId(fileId);
            int count = standardInfo != null ? 1 : 0;
            result.addImportCount("标准信息", count);

            if (standardInfo != null) {
                log.info("导入标准信息完成: 标准编号={}, 标准名称={}",
                        standardInfo.getStandardNo(), standardInfo.getStandardName());
            } else {
                log.warn("标准信息导入后查询为空");
            }
        } catch (Exception e) {
            log.error("导入标准信息失败", e);
            throw new RuntimeException("导入标准信息失败: " + e.getMessage(), e);
        }
    }

    /**
     * 导入前言
     */
    private void importForeword(Long fileId, String sheetName,
                                File tempFile, ExcelImportResult result) {
        try {
            log.info("开始导入前言，fileId: {}, sheet: {}", fileId, sheetName);

            // 先删除可能存在的旧数据
            forewordMapper.deleteByFileId(fileId);

            // 1. 先直接读取数据调试
            List<Map<Integer, String>> rawData = EasyExcel.read(tempFile)
                    .sheet(sheetName)
                    .headRowNumber(0)
                    .doReadSync();

            log.info("直接读取到 {} 行数据", rawData.size());

            // 打印第一行数据
            if (!rawData.isEmpty()) {
                Map<Integer, String> firstRow = rawData.get(0);
                log.info("第一行数据:");
                for (Map.Entry<Integer, String> entry : firstRow.entrySet()) {
                    String value = entry.getValue();
                    if (value != null) {
                        log.info("  列{}: {} 字符", entry.getKey(), value.length());
                        if (entry.getKey() == 0) {
                            log.info("    A列内容: '{}'", value);
                        }
                    } else {
                        log.info("  列{}: null", entry.getKey());
                    }
                }
            }

            // 2. 使用你的监听器
            ForewordListener listener = new ForewordListener(sheetName);

            EasyExcel.read(tempFile)
                    .sheet(sheetName)
                    .headRowNumber(0)
                    .registerReadListener(listener)
                    .doRead();

            // 3. 检查监听器结果
            Map<String, String> contentMap = listener.getContentMap();
            log.info("监听器解析到 {} 个章节:", contentMap.size());

            for (Map.Entry<String, String> entry : contentMap.entrySet()) {
                log.info("  章节[{}]: {} 字符",
                        entry.getKey(), entry.getValue().length());
            }

            if (!contentMap.isEmpty()) {
                ExcelForeword foreword = new ExcelForeword();
                foreword.setFileId(fileId);
                foreword.setForewordContent(contentMap.getOrDefault("前言", ""));
                foreword.setIntroduction(contentMap.getOrDefault("引言", ""));
                foreword.setScopeContent(contentMap.getOrDefault("范围", ""));
                foreword.setNormativeReferences(contentMap.getOrDefault("规范性引用文件", ""));
                foreword.setNamingContent(contentMap.getOrDefault("命名", ""));
                // 注意：实体类需要添加setCreateTime方法

                // 调试：检查字段内容
                log.info("准备保存的数据:");
                log.info("  forewordContent: {} 字符",
                        foreword.getForewordContent() != null ? foreword.getForewordContent().length() : 0);

                int insertResult = forewordMapper.insert(foreword);

                if (insertResult > 0) {
                    result.addImportCount("前言", 1);
                    log.info("导入前言信息完成");
                } else {
                    log.error("导入前言信息失败，数据库插入返回0");
                    result.addImportCount("前言", 0);
                }
            } else {
                log.warn("前言sheet未找到有效数据");
                result.addImportCount("前言", 0);
            }
        } catch (Exception e) {
            log.error("导入前言失败", e);
            throw new RuntimeException("导入前言失败: " + e.getMessage(), e);
        }
    }

    /**
     * 导入术语定义
     */
    private void importTermDefinition(Long fileId, String sheetName,
                                      File tempFile, ExcelImportResult result) {
        try {
            log.info("开始导入术语定义，fileId: {}, sheet: {}", fileId, sheetName);

            // 先删除可能存在的旧数据
            termDefinitionMapper.deleteByFileId(fileId);

            TermDefinitionListener listener = new TermDefinitionListener(termDefinitionMapper, fileId);
            EasyExcel.read(tempFile)
                    .sheet(sheetName)
                    .head(ExcelTermDefinition.class)
                    .registerReadListener(listener)
                    .doRead();

            int count = termDefinitionMapper.countByFileId(fileId);
            result.addImportCount("术语定义", count);
            log.info("导入术语定义完成: {} 条", count);
        } catch (Exception e) {
            log.error("导入术语定义失败", e);
            throw new RuntimeException("导入术语定义失败: " + e.getMessage(), e);
        }
    }

    /**
     * 导入检验要求
     */
    private void importInspectionRequirement(Long fileId, String sheetName,
                                             File tempFile, ExcelImportResult result) {
        try {
            log.info("开始导入检验要求，fileId: {}, sheet: {}", fileId, sheetName);

            // 先删除可能存在的旧数据
            inspectionRequirementMapper.deleteByFileId(fileId);

            InspectionRequirementListener listener = new InspectionRequirementListener(inspectionRequirementMapper, fileId);
            EasyExcel.read(tempFile)
                    .sheet(sheetName)
                    .head(ExcelInspectionRequirement.class)
                    .registerReadListener(listener)
                    .doRead();

            int count = inspectionRequirementMapper.countByFileId(fileId);
            result.addImportCount("检验要求", count);
            log.info("导入检验要求完成: {} 条", count);
        } catch (Exception e) {
            log.error("导入检验要求失败", e);
            throw new RuntimeException("导入检验要求失败: " + e.getMessage(), e);
        }
    }

    /**
     * 导入其他要求
     */
    private void importOtherRequirement(Long fileId, String sheetName,
                                        File tempFile, ExcelImportResult result) {
        try {
            log.info("开始导入其他要求: fileId={}", fileId);

            // 1. 删除旧数据
            otherRequirementMapper.deleteByFileId(fileId);

            // 2. 创建监听器 - 直接new，不再依赖Spring注入
            OtherRequirementListener listener = new OtherRequirementListener(otherRequirementMapper, fileId);

            // 3. 读取Excel
            EasyExcel.read(tempFile)
                    .sheet(sheetName)
                    .head(ExcelOtherRequirement.class)
                    .registerReadListener(listener)
                    .doRead();

            // 4. 统计结果
            int count = otherRequirementMapper.countByFileId(fileId);
            result.addImportCount("其他要求", count);

            log.info("其他要求导入完成: {} 条", count);

        } catch (Exception e) {
            log.error("导入其他要求失败", e);
            throw new RuntimeException("导入其他要求失败: " + e.getMessage(), e);
        }
    }

    /**
     * 导入试验方法
     */
    private void importTestMethod(Long fileId, String sheetName,
                                  File tempFile, ExcelImportResult result) {
        try {
            log.info("开始导入试验方法，fileId: {}, sheet: {}", fileId, sheetName);

            // 先删除可能存在的旧数据
            testMethodMapper.deleteByFileId(fileId);

            // 1. 先直接读取数据调试
            List<Map<Integer, String>> rawData = EasyExcel.read(tempFile)
                    .sheet(sheetName)
                    .headRowNumber(0)
                    .doReadSync();

            log.info("试验方法表直接读取到 {} 行数据", rawData.size());

            // 打印前几行数据调试
            int debugRows = Math.min(3, rawData.size());
            for (int i = 0; i < debugRows; i++) {
                Map<Integer, String> row = rawData.get(i);
                String projectNo = row.get(0);
                String projectName = row.get(1);
                String testMethod = row.get(2);

                log.info("试验方法第{}行: 编号={}, 名称={}, 方法长度={}",
                        i,
                        projectNo,
                        projectName,
                        testMethod != null ? testMethod.length() : 0);

                if (i == 0) {
                    // 检查是否是表头
                    boolean isHeader = false;
                    if (projectNo != null && (projectNo.contains("项目编号") || projectNo.contains("project_no"))) {
                        isHeader = true;
                    }
                    if (projectName != null && (projectName.contains("项目名称") || projectName.contains("project_name"))) {
                        isHeader = true;
                    }
                    if (testMethod != null && (testMethod.contains("试验方法") || testMethod.contains("test_method"))) {
                        isHeader = true;
                    }

                    if (isHeader) {
                        log.info("检测到表头，第一行将被跳过");
                    }
                }
            }

            // 2. 使用监听器解析
            TestMethodListener listener = new TestMethodListener(fileId, sheetName);

            EasyExcel.read(tempFile)
                    .sheet(sheetName)
                    .headRowNumber(0)
                    .registerReadListener(listener)
                    .doRead();

            // 3. 获取解析结果
            List<ExcelTestMethod> testMethods = listener.getTestMethods();
            int validCount = listener.getValidRows();

            log.info("试验方法解析结果: 总行数={}, 有效数据={}",
                    listener.getTotalRows(), validCount);

            if (validCount > 0) {
                // 批量插入
                int batchSize = 100; // 每批插入100条
                int totalInserted = 0;

                for (int i = 0; i < testMethods.size(); i += batchSize) {
                    int endIndex = Math.min(i + batchSize, testMethods.size());
                    List<ExcelTestMethod> batchList = testMethods.subList(i, endIndex);

                    int inserted = testMethodMapper.batchInsert(batchList);
                    totalInserted += inserted;

                    log.debug("批量插入试验方法 {} - {} 条，成功 {} 条",
                            i + 1, endIndex, inserted);
                }

                if (totalInserted > 0) {
                    result.addImportCount("试验方法", totalInserted);
                    log.info("导入试验方法完成，共导入 {} 条数据", totalInserted);
                } else {
                    log.error("导入试验方法失败，数据库插入返回0");
                    result.addImportCount("试验方法", 0);
                }
            } else {
                log.warn("试验方法sheet未找到有效数据");
                result.addImportCount("试验方法", 0);
            }
        } catch (Exception e) {
            log.error("导入试验方法失败", e);
            throw new RuntimeException("导入试验方法失败: " + e.getMessage(), e);
        }
    }

    /**
     * 导入附录
     */
    private void importAppendix(Long fileId, String sheetName,
                                File tempFile, ExcelImportResult result) {
        try {
            log.info("开始导入附录，fileId: {}, sheet: {}", fileId, sheetName);

            // 1. 删除该sheet对应的旧数据
            String appendixCode = extractAppendixCode(sheetName);
            appendixMapper.deleteByFileIdAndCode(fileId, appendixCode);

            // 2. 创建监听器
            AppendixListener listener = new AppendixListener(appendixMapper, fileId, sheetName);

            // 3. 读取Excel - 指定只读取第一行（A1单元格）
            // 使用headRowNumber(0)表示从第一行开始读取
            // 使用sheet(sheetName)指定具体的工作表
            EasyExcel.read(tempFile)
                    .sheet(sheetName)
                    .headRowNumber(0)  // 从第一行开始读
                    .registerReadListener(listener)
                    .doRead();

            // 4. 等待监听器处理完成
            Thread.sleep(300); // 减少等待时间

            // 5. 检查是否成功导入
            int count = appendixMapper.countByFileIdAndCode(fileId, appendixCode);
            if (count > 0) {
                result.addImportCount("附录", 1);
                log.info("导入附录 {} 成功", sheetName);
            } else {
                log.warn("附录 {} 导入后数据库中没有数据", sheetName);
                result.addImportCount("附录", 0);
            }

        } catch (Exception e) {
            log.error("导入附录失败: {}", sheetName, e);
            result.addImportCount("附录", 0);
        }
    }

    /**
     * 提取附录代码
     */
    private String extractAppendixCode(String sheetName) {
        if (sheetName.contains("附录")) {
            // 寻找"附录"后面的字母或数字
            int start = sheetName.indexOf("附录");
            for (int i = start + 2; i < sheetName.length(); i++) {
                char c = sheetName.charAt(i);
                if (Character.isLetterOrDigit(c)) {
                    return String.valueOf(c);
                }
            }
        }
        // 默认返回第一个非空字符
        for (char c : sheetName.toCharArray()) {
            if (Character.isLetterOrDigit(c)) {
                return String.valueOf(c);
            }
        }
        return "A"; // 默认值
    }

    /**
     * 获取附录标题
     */
    private String getAppendixTitle(String sheetName, List<Map<Integer, String>> data) {
        // 默认使用sheet名称
        String title = sheetName;

        // 尝试从第一行获取标题
        if (!data.isEmpty() && data.get(0) != null) {
            for (String cell : data.get(0).values()) {
                if (cell != null && cell.contains("附录")) {
                    title = cell.trim();
                    break;
                }
            }
        }

        // 截断过长的标题
        if (title.length() > 200) {
            title = title.substring(0, 200);
        }

        return title;
    }

    /**
     * 获取附录排序顺序
     */
    private int getAppendixOrder(String appendixCode) {
        if (appendixCode == null || appendixCode.isEmpty()) {
            return 0;
        }

        char firstChar = appendixCode.charAt(0);
        if (firstChar >= 'A' && firstChar <= 'Z') {
            return firstChar - 'A' + 1;
        } else if (firstChar >= 'a' && firstChar <= 'z') {
            return firstChar - 'a' + 1;
        } else if (Character.isDigit(firstChar)) {
            return Integer.parseInt(appendixCode);
        }

        return 0;
    }

    /**
     * 根据文件ID获取导入结果
     */
    public ExcelImportResult getImportResult(Long fileId) {
        ExcelFileRecord record = fileRecordMapper.selectById(fileId);
        if (record == null) {
            return new ExcelImportResult(false, "文件记录不存在");
        }

        ExcelImportResult result = new ExcelImportResult();
        result.setSuccess(record.getStatus() == ExcelFileRecord.STATUS_COMPLETED);
        result.setMessage(record.getRemark());
        result.setFileId(fileId);

        // 获取各表数据量
        result.addImportCount("标准信息",
                standardInfoMapper.selectByFileId(fileId) != null ? 1 : 0);
        result.addImportCount("术语定义",
                termDefinitionMapper.countByFileId(fileId));
        result.addImportCount("检验要求",
                inspectionRequirementMapper.countByFileId(fileId));
        result.addImportCount("其他要求",
                otherRequirementMapper.countByFileId(fileId));
        result.addImportCount("附录",
                appendixMapper.countByFileId(fileId));

        // 设置标准信息
        ExcelStandardInfo standardInfo = standardInfoMapper.selectByFileId(fileId);
        if (standardInfo != null) {
            result.setStandardNo(standardInfo.getStandardNo());
            result.setStandardName(standardInfo.getStandardName());
        }

        return result;
    }

    /**
     * 获取文件导入状态
     */
    public Map<String, Object> getImportStatus(Long fileId) {
        ExcelFileRecord record = fileRecordMapper.selectById(fileId);
        if (record == null) {
            return Map.of("exists", false);
        }

        return Map.of(
                "exists", true,
                "fileId", fileId,
                "fileName", record.getOriginalFileName(),
                "status", record.getStatus(),
                "statusText", getStatusText(record.getStatus()),
                "uploadTime", record.getUploadTime(),
                "remark", record.getRemark()
        );
    }

    private String getStatusText(int status) {
        switch (status) {
            case ExcelFileRecord.STATUS_PROCESSING:
                return "处理中";
            case ExcelFileRecord.STATUS_COMPLETED:
                return "已完成";
            case ExcelFileRecord.STATUS_FAILED:
                return "失败";
            default:
                return "未知";
        }
    }
}