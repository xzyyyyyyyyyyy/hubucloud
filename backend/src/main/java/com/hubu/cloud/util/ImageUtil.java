package com.hubu.cloud.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 图片处理工具类
 * 处理Base64图片的保存和访问
 */
@Component
public class ImageUtil {

    @Value("${app.upload.path:uploads}")
    private String uploadPath;

    /**
     * 保存Base64图片到本地文件系统
     * 
     * @param base64Data Base64编码的图片数据，格式：data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAA...
     * @return 返回可访问的图片URL，如：/files/2024/01/01/xxx.png
     */
    public String saveBase64Image(String base64Data) {
        if (!StringUtils.hasText(base64Data)) {
            return null;
        }

        try {
            // 解析Base64数据
            String[] parts = base64Data.split(",");
            if (parts.length != 2) {
                throw new IllegalArgumentException("无效的Base64图片数据格式");
            }

            String header = parts[0]; // data:image/png;base64
            String data = parts[1];   // 实际的Base64数据

            // 提取图片格式
            String format = extractImageFormat(header);
            if (format == null) {
                throw new IllegalArgumentException("不支持的图片格式");
            }

            // 解码Base64数据
            byte[] imageBytes = Base64.getDecoder().decode(data);
            
            // 验证文件大小 (最大30MB, 原10MB 已提升)
            if (imageBytes.length > 30L * 1024 * 1024) {
                throw new IllegalArgumentException("图片文件过大，最大支持30MB");
            }

            // 生成保存路径
            String datePath = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            String fileName = generateUniqueFileName() + "." + format;
            
            Path fullUploadPath = Paths.get(uploadPath, datePath);
            if (!Files.exists(fullUploadPath)) {
                Files.createDirectories(fullUploadPath);
            }

            // 保存文件
            Path filePath = fullUploadPath.resolve(fileName);
            Files.write(filePath, imageBytes);

            // 返回访问URL（不包含/api前缀，因为context-path已经是/api）
            return "/files/" + datePath + "/" + fileName;

        } catch (Exception e) {
            throw new RuntimeException("图片保存失败: " + e.getMessage(), e);
        }
    }

    /**
     * 从Base64 header中提取图片格式
     */
    private String extractImageFormat(String header) {
        if (header.contains("image/jpeg") || header.contains("image/jpg")) {
            return "jpg";
        } else if (header.contains("image/png")) {
            return "png";
        } else if (header.contains("image/gif")) {
            return "gif";
        } else if (header.contains("image/webp")) {
            return "webp";
        }
        return null;
    }

    /**
     * 生成唯一文件名
     */
    private String generateUniqueFileName() {
        return System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8);
    }

    /**
     * 删除图片文件
     * 
     * @param imageUrl 图片URL，如：/files/2024/01/01/xxx.png
     * @return 是否删除成功
     */
    public boolean deleteImage(String imageUrl) {
        if (!StringUtils.hasText(imageUrl) || !imageUrl.startsWith("/files/")) {
            return false;
        }

        try {
            String relativePath = imageUrl.substring("/files/".length());
            Path filePath = Paths.get(uploadPath, relativePath);
            
            if (Files.exists(filePath)) {
                Files.delete(filePath);
                return true;
            }
        } catch (IOException e) {
            // 静默处理删除失败的情况
        }
        
        return false;
    }

    /**
     * 检查是否为Base64图片数据
     */
    public boolean isBase64Image(String data) {
        return StringUtils.hasText(data) && 
               data.startsWith("data:image/") && 
               data.contains(";base64,");
    }
}
