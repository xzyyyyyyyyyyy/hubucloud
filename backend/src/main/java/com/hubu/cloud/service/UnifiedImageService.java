package com.hubu.cloud.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.UUID;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * 统一图片服务
 * 支持 MultipartFile 上传和 Base64 图片处理
 */
@Service
public class UnifiedImageService {

    @Value("${file.upload.base-path:/uploads}")
    private String basePath;

    private static final Pattern BASE64_PATTERN = Pattern.compile("^data:image/[a-zA-Z]+;base64,");

    /**
     * 保存上传的图片文件
     */
    public String saveUploadedImage(MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("上传文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        String ext = originalFilename != null && originalFilename.contains(".") 
            ? originalFilename.substring(originalFilename.lastIndexOf('.')) : ".jpg";
        String filename = UUID.randomUUID() + ext;
        
        Path dir = Paths.get(basePath);
        if (!Files.exists(dir)) {
            Files.createDirectories(dir);
        }
        
        Path filePath = dir.resolve(filename);
        file.transferTo(filePath);
        
        return "/uploads/" + filename;
    }

    /**
     * 保存 Base64 编码的图片
     */
    public String saveBase64Image(String base64Data) throws IOException {
        if (base64Data == null || base64Data.trim().isEmpty()) {
            throw new IllegalArgumentException("Base64 图片数据不能为空");
        }

        // 检查是否是有效的 Base64 图片格式
        if (!isBase64Image(base64Data)) {
            throw new IllegalArgumentException("无效的 Base64 图片格式");
        }

        // 提取文件类型
        String mimeType = base64Data.substring(base64Data.indexOf(':') + 1, base64Data.indexOf(';'));
        String ext = getExtensionFromMimeType(mimeType);
        
        // 提取实际的 Base64 数据
        String actualBase64 = base64Data.substring(base64Data.indexOf(',') + 1);
        
        // 解码 Base64 数据
        byte[] decodedBytes = Base64.getDecoder().decode(actualBase64);
        
        // 生成文件名
        String filename = UUID.randomUUID() + ext;
        
        // 确保目录存在
        Path dir = Paths.get(basePath);
        if (!Files.exists(dir)) {
            Files.createDirectories(dir);
        }
        
        // 写入文件
        Path filePath = dir.resolve(filename);
        Files.write(filePath, decodedBytes);
        
        return "/uploads/" + filename;
    }

    /**
     * 检查是否是 Base64 图片格式
     */
    public boolean isBase64Image(String base64Data) {
        if (base64Data == null || base64Data.trim().isEmpty()) {
            return false;
        }
        return BASE64_PATTERN.matcher(base64Data).find();
    }

    /**
     * 删除图片文件
     */
    public boolean deleteImage(String imageUrl) {
        if (imageUrl == null || imageUrl.trim().isEmpty()) {
            return false;
        }

        try {
            // 如果是相对路径，转换为文件系统路径
            if (imageUrl.startsWith("/uploads/")) {
                String filename = imageUrl.substring("/uploads/".length());
                Path filePath = Paths.get(basePath).resolve(filename);
                if (Files.exists(filePath)) {
                    Files.delete(filePath);
                    return true;
                }
            }
        } catch (IOException e) {
            // 记录日志但不抛出异常
            System.err.println("删除图片文件失败: " + imageUrl + ", 错误: " + e.getMessage());
        }
        
        return false;
    }

    /**
     * 根据 MIME 类型获取文件扩展名
     */
    private String getExtensionFromMimeType(String mimeType) {
        switch (mimeType.toLowerCase()) {
            case "image/jpeg":
                return ".jpg";
            case "image/png":
                return ".png";
            case "image/gif":
                return ".gif";
            case "image/webp":
                return ".webp";
            case "image/bmp":
                return ".bmp";
            default:
                return ".jpg"; // 默认使用 jpg
        }
    }
}
