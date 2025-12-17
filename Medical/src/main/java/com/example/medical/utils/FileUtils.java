package com.example.medical.utils;

import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

public class FileUtils {

    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy/MM/dd");

    /**
     * 保存上传的文件到本地
     */
    public static String saveUploadFile(MultipartFile file, String basePath) throws IOException {
        // 生成唯一的文件名
        String originalFilename = file.getOriginalFilename();
        String fileExtension = getFileExtension(originalFilename);
        String storedFileName = UUID.randomUUID().toString() + fileExtension;

        // 按日期创建目录
        String datePath = DATE_FORMAT.format(new Date());
        String fullPath = basePath + "/" + datePath;

        // 创建目录
        Path dirPath = Paths.get(fullPath);
        if (!Files.exists(dirPath)) {
            Files.createDirectories(dirPath);
        }

        // 保存文件
        String filePath = fullPath + "/" + storedFileName;
        Path targetPath = Paths.get(filePath);
        Files.copy(file.getInputStream(), targetPath);

        return filePath;
    }

    /**
     * 获取文件扩展名
     */
    public static String getFileExtension(String filename) {
        if (filename == null || filename.lastIndexOf(".") == -1) {
            return "";
        }
        return filename.substring(filename.lastIndexOf("."));
    }

    /**
     * 生成文件存储的相对路径
     */
    public static String generateFilePath(String basePath) {
        String datePath = DATE_FORMAT.format(new Date());
        return basePath + "/" + datePath + "/" + UUID.randomUUID().toString() + ".xlsx";
    }

    /**
     * 检查文件是否为Excel格式
     */
    public static boolean isExcelFile(MultipartFile file) {
        String contentType = file.getContentType();
        String originalFilename = file.getOriginalFilename();

        return (contentType != null && contentType.startsWith("application/vnd.")) ||
                (originalFilename != null &&
                        (originalFilename.endsWith(".xlsx") || originalFilename.endsWith(".xls")));
    }

    /**
     * 删除文件
     */
    public static boolean deleteFile(String filePath) {
        try {
            File file = new File(filePath);
            return file.delete();
        } catch (Exception e) {
            return false;
        }
    }
}