package com.example.medical.service;

import com.example.medical.dto.ProductInfoDTO;
import com.example.medical.dto.TechnicalRequirementItemDTO;
import com.example.medical.dto.TechnicalRequirementRequestDTO;
import org.apache.poi.xwpf.usermodel.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Service
public class TechnicalRequirementService {

    // 文件保存目录 - 改为您指定的路径
    @Value("${word.save.directory:D:/2025_12_15houduan/Medical/}")
    private String saveDirectory;

    /**
     * 导出医疗器械产品技术要求Word文档
     * @param requestDTO 技术要求请求参数
     * @return Word文档的字节数组
     */
    public byte[] exportTechnicalRequirement(TechnicalRequirementRequestDTO requestDTO) {
        // 参数校验
        if (requestDTO == null) {
            throw new IllegalArgumentException("请求参数不能为空");
        }

        if (requestDTO.getProductInfo() == null) {
            throw new IllegalArgumentException("产品信息不能为空");
        }

        // 打印调试信息
        System.out.println("[TechnicalRequirementService] 开始导出技术要求文档");
        System.out.println("[TechnicalRequirementService] 产品名称: " + requestDTO.getProductInfo().getName());

        // 创建Word文档
        XWPFDocument document = new XWPFDocument();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        try {
            System.out.println("[TechnicalRequirementService] 开始创建word文档");
            System.out.println("[TechnicalRequirementService] 保存目录: " + saveDirectory);

            // 添加标题
            addTitle(document, requestDTO.getProductInfo());

            // 导出产品信息
            exportProductInfo(document, requestDTO.getProductInfo());

            // 导出性能指标
            if (requestDTO.getPerformanceIndicators() != null && !requestDTO.getPerformanceIndicators().isEmpty()) {
                exportTechnicalItems(document, "二、性能指标", requestDTO.getPerformanceIndicators());
            }

            // 导出检验方法
            if (requestDTO.getTestMethods() != null && !requestDTO.getTestMethods().isEmpty()) {
                exportTechnicalItems(document, "三、检验方法", requestDTO.getTestMethods());
            }

            // 导出术语
            if (requestDTO.getTerms() != null && !requestDTO.getTerms().isEmpty()) {
                exportTechnicalItems(document, "四、术语", requestDTO.getTerms());
            }

            // 导出附录
            if (requestDTO.getAppendixes() != null && !requestDTO.getAppendixes().isEmpty()) {
                exportTechnicalItems(document, "五、附录", requestDTO.getAppendixes());
            }

            // 写入字节数组
            document.write(baos);
            byte[] result = baos.toByteArray();

            System.out.println("[TechnicalRequirementService] Word文档创建成功，字节大小: " + result.length);

            // 保存到本地文件
            saveToLocalFile(result, requestDTO);

            return result;

        } catch (IOException e) {
            System.err.println("[TechnicalRequirementService] 创建Word文档失败: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("创建Word文档失败", e);
        } finally {
            try {
                if (document != null) {
                    document.close();
                }
                if (baos != null) {
                    baos.close();
                }
                System.out.println("[TechnicalRequirementService] Word文档资源已释放");
            } catch (IOException e) {
                System.err.println("[TechnicalRequirementService] 关闭资源失败: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    /**
     * 添加文档标题
     */
    private void addTitle(XWPFDocument document, ProductInfoDTO productInfo) {
        System.out.println("[TechnicalRequirementService] 添加文档标题");
        XWPFParagraph titleParagraph = document.createParagraph();
        titleParagraph.setAlignment(ParagraphAlignment.CENTER);

        XWPFRun titleRun = titleParagraph.createRun();
        titleRun.setText("医疗器械产品技术要求");
        titleRun.setFontSize(18);
        titleRun.setBold(true);
        titleRun.setFontFamily("宋体");

        // 添加空行
        document.createParagraph();
    }

    /**
     * 导出产品信息
     */
    private void exportProductInfo(XWPFDocument document, ProductInfoDTO productInfo) {
        System.out.println("[TechnicalRequirementService] 导出产品信息");

        // 章节标题
        XWPFParagraph sectionPara = document.createParagraph();
        XWPFRun sectionRun = sectionPara.createRun();
        sectionRun.setText("一、产品信息");
        sectionRun.setFontSize(16);
        sectionRun.setBold(true);
        sectionRun.setFontFamily("宋体");

        // 添加空行
        document.createParagraph();

        // 产品技术要求编号
        String requirementNo = cleanString(productInfo.getRequirementNo());
        if (requirementNo != null && !requirementNo.isEmpty()) {
            addProductInfoItem(document, "1.1 医疗器械产品技术要求编号：", requirementNo);
        } else {
            addProductInfoItem(document, "1.1 医疗器械产品技术要求编号：", "（待填写）");
        }

        // 产品名称
        String productName = cleanString(productInfo.getName());
        if (productName != null && !productName.isEmpty()) {
            addProductInfoItem(document, "1.2 产品名称：", productName);
        } else {
            addProductInfoItem(document, "1.2 产品名称：", "（待填写）");
        }

        // 产品型号/规格
        String modelSpec = cleanString(productInfo.getModelSpecification());
        if (modelSpec != null && !modelSpec.isEmpty()) {
            addProductInfoItem(document, "1.3 产品型号/规格及其划分说明：", modelSpec);
        } else {
            addProductInfoItem(document, "1.3 产品型号/规格及其划分说明：", "（待填写）");
        }

        // 适用标准
        XWPFParagraph standardsPara = document.createParagraph();
        XWPFRun standardsRun = standardsPara.createRun();
        standardsRun.setText("1.4 适用标准：");
        standardsRun.setFontSize(12);
        standardsRun.setFontFamily("宋体");

        if (productInfo.getStandards() != null && !productInfo.getStandards().isEmpty()) {
            for (int i = 0; i < productInfo.getStandards().size(); i++) {
                String standard = cleanString(productInfo.getStandards().get(i));
                if (standard != null && !standard.isEmpty()) {
                    XWPFParagraph standardPara = document.createParagraph();
                    XWPFRun standardRun = standardPara.createRun();
                    standardRun.setText("   " + (i + 1) + ". " + standard);
                    standardRun.setFontSize(12);
                    standardRun.setFontFamily("宋体");
                }
            }
        } else {
            XWPFParagraph noStandardPara = document.createParagraph();
            XWPFRun noStandardRun = noStandardPara.createRun();
            noStandardRun.setText("   （无适用标准）");
            noStandardRun.setFontSize(12);
            noStandardRun.setFontFamily("宋体");
            noStandardRun.setColor("808080");
        }

        // 添加空行
        document.createParagraph();
    }

    /**
     * 添加产品信息项
     */
    private void addProductInfoItem(XWPFDocument document, String label, String value) {
        XWPFParagraph paragraph = document.createParagraph();
        XWPFRun run = paragraph.createRun();
        run.setText(label + value);
        run.setFontSize(12);
        run.setFontFamily("宋体");
    }

    /**
     * 导出技术要求项（通用方法）
     */
    private void exportTechnicalItems(XWPFDocument document, String sectionTitle, List<TechnicalRequirementItemDTO> items) {
        System.out.println("[TechnicalRequirementService] 导出" + sectionTitle + "，数量: " + items.size());

        // 添加章节标题
        XWPFParagraph sectionParagraph = document.createParagraph();
        XWPFRun sectionRun = sectionParagraph.createRun();
        sectionRun.setText(sectionTitle);
        sectionRun.setFontSize(16);
        sectionRun.setBold(true);
        sectionRun.setFontFamily("宋体");

        // 添加空行
        document.createParagraph();

        // 导出每个技术要求项
        for (int i = 0; i < items.size(); i++) {
            TechnicalRequirementItemDTO item = items.get(i);

            // 添加标题
            String title = cleanString(item.getTitle());
            if (title != null && !title.isEmpty()) {
                addItemTitle(document, title, item.getHeadingLevel());
            } else {
                System.out.println("[TechnicalRequirementService] 发现空标题的项目: " + item);
            }

            // 添加内容
            String content = cleanString(item.getContent());
            if (content != null && !content.isEmpty()) {
                addItemContent(document, content);
            } else {
                System.out.println("[TechnicalRequirementService] 发现空内容的项目: " + item);
                // 添加占位符
                addPlaceholderContent(document);
            }

            // 在最后一项不添加空行
            if (i < items.size() - 1) {
                document.createParagraph();
            }
        }

        // 章节结束后添加空行
        document.createParagraph();
    }

    /**
     * 添加项目标题
     */
    private void addItemTitle(XWPFDocument document, String title, Integer headingLevel) {
        XWPFParagraph titlePara = document.createParagraph();
        XWPFRun titleRun = titlePara.createRun();
        titleRun.setText(title);
        titleRun.setBold(true);
        titleRun.setFontFamily("黑体");

        // 根据标题级别设置字体大小
        if (headingLevel != null) {
            switch (headingLevel) {
                case 1:
                    titleRun.setFontSize(14);
                    break;
                case 2:
                    titleRun.setFontSize(13);
                    break;
                case 3:
                    titleRun.setFontSize(12);
                    break;
                default:
                    titleRun.setFontSize(12);
                    break;
            }
        } else {
            titleRun.setFontSize(12);
        }
    }

    /**
     * 添加项目内容
     */
    private void addItemContent(XWPFDocument document, String content) {
        XWPFParagraph contentPara = document.createParagraph();
        XWPFRun contentRun = contentPara.createRun();
        contentRun.setText(content);
        contentRun.setFontSize(12);
        contentRun.setFontFamily("宋体");
    }

    /**
     * 添加占位符内容
     */
    private void addPlaceholderContent(XWPFDocument document) {
        XWPFParagraph placeholderPara = document.createParagraph();
        XWPFRun placeholderRun = placeholderPara.createRun();
        placeholderRun.setText("（内容待补充）");
        placeholderRun.setFontSize(12);
        placeholderRun.setFontFamily("宋体");
        placeholderRun.setColor("808080");
    }

    /**
     * 清理字符串，将"undefined"和null都替换为空字符串
     */
    private String cleanString(String input) {
        if (input == null) {
            return "";
        }
        // 检查是否是"undefined"字符串
        if ("undefined".equalsIgnoreCase(input.trim())) {
            return "";
        }
        return input.trim();
    }

    /**
     * 保存到本地文件
     */
    private void saveToLocalFile(byte[] wordBytes, TechnicalRequirementRequestDTO requestDTO) {
        try {
            // 确保目录存在
            File dir = new File(saveDirectory);
            if (!dir.exists()) {
                boolean created = dir.mkdirs();
                if (created) {
                    System.out.println("创建目录成功: " + dir.getAbsolutePath());
                } else {
                    System.err.println("创建目录失败: " + dir.getAbsolutePath());
                }
            }

            // 检查目录是否可写
            if (!dir.canWrite()) {
                System.err.println("目录不可写: " + dir.getAbsolutePath());
                return;
            }

            // 生成文件名
            String fileName = generateLocalFileName(requestDTO);
            File file = new File(dir, fileName);

            // 写入文件
            try (FileOutputStream fos = new FileOutputStream(file)) {
                fos.write(wordBytes);
            }

            System.out.println("文档已保存到本地: " + file.getAbsolutePath());
            System.out.println("文件大小: " + file.length() + " 字节");

        } catch (Exception e) {
            System.err.println("保存到本地文件失败: " + e.getMessage());
            e.printStackTrace();
            // 注意：这里不抛出异常，因为保存到本地是可选的
        }
    }

    /**
     * 生成本地文件名
     */
    private String generateLocalFileName(TechnicalRequirementRequestDTO requestDTO) {
        StringBuilder fileName = new StringBuilder();

        // 使用产品名称
        if (requestDTO.getProductInfo() != null && requestDTO.getProductInfo().getName() != null) {
            String productName = requestDTO.getProductInfo().getName().trim();
            // 清理非法字符
            productName = productName.replaceAll("[\\\\/:*?\"<>|]", "_");
            fileName.append(productName);
        } else {
            fileName.append("医疗器械技术要求");
        }

        // 添加时间戳
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String random = String.valueOf((int)(Math.random() * 10000));

        fileName.append("_")
                .append(timestamp)
                .append("_")
                .append(random)
                .append(".docx");

        return fileName.toString();
    }
}