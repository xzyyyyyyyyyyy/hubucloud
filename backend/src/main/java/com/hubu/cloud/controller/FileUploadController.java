package com.hubu.cloud.controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传控制器
 */
@RestController
@RequestMapping("/upload")
public class FileUploadController {

    @Value("${app.upload.path:uploads}")
    private String uploadPath;

    // 配置中的最大文件大小已通过常量 MAX_FILE_SIZE 控制，如需动态可改造

    // 允许的图片格式
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            ".jpg", ".jpeg", ".png", ".gif", ".webp", ".bmp"
    );

    // 最大文件大小 (30MB) - 与 application.yml/app.upload.max-file-size 配置保持一致
    private static final long MAX_FILE_SIZE = 30L * 1024 * 1024;

    /**
     * 单文件上传
     */
    @PostMapping("/single")
    public ResponseEntity<Map<String, Object>> uploadSingle(@RequestParam("file") MultipartFile file) {
        System.out.println("=== 文件上传请求到达 ===");
        System.out.println("请求路径: /upload/single (完整路径: /api/upload/single)");
        System.out.println("文件名：" + file.getOriginalFilename());
        System.out.println("文件大小：" + file.getSize() + " bytes");
        System.out.println("文件类型：" + file.getContentType());
        System.out.println("=== 开始处理文件上传 ===");
        
        try {
            return uploadFile(file);
        } catch (Exception e) {
            System.err.println("文件上传异常：" + e.getMessage());
            e.printStackTrace();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "上传失败：" + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 多文件上传
     */
    @PostMapping("/multiple")
    public ResponseEntity<Map<String, Object>> uploadMultiple(@RequestParam("files") MultipartFile[] files) {
        Map<String, Object> response = new HashMap<>();
        List<Map<String, String>> uploadedFiles = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        for (MultipartFile file : files) {
            try {
                ResponseEntity<Map<String, Object>> result = uploadFile(file);
                if (result.getStatusCode().is2xxSuccessful()) {
                    Map<String, Object> fileResult = result.getBody();
                    if (fileResult != null && (Boolean) fileResult.get("success")) {
                        Map<String, String> fileInfo = new HashMap<>();
                        fileInfo.put("originalName", (String) fileResult.get("originalName"));
                        fileInfo.put("fileName", (String) fileResult.get("fileName"));
                        fileInfo.put("url", (String) fileResult.get("url"));
                        fileInfo.put("size", fileResult.get("size").toString());
                        uploadedFiles.add(fileInfo);
                    }
                } else {
                    errors.add("上传失败: " + file.getOriginalFilename());
                }
            } catch (Exception e) {
                errors.add("上传失败: " + file.getOriginalFilename() + " - " + e.getMessage());
            }
        }

        response.put("success", errors.isEmpty());
        response.put("uploadedFiles", uploadedFiles);
        response.put("totalCount", uploadedFiles.size());
        if (!errors.isEmpty()) {
            response.put("errors", errors);
        }
        response.put("message", errors.isEmpty() ? 
            "成功上传 " + uploadedFiles.size() + " 个文件" : 
            "部分文件上传失败");

        return ResponseEntity.ok(response);
    }

    /**
     * 处理单个文件上传的核心方法
     */
    private ResponseEntity<Map<String, Object>> uploadFile(MultipartFile file) {
        Map<String, Object> response = new HashMap<>();

        try {
            // 验证文件
            String validationError = validateFile(file);
            if (validationError != null) {
                response.put("success", false);
                response.put("message", validationError);
                return ResponseEntity.badRequest().body(response);
            }

            // 创建上传目录
            String datePath = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            String fullUploadPath = uploadPath + File.separator + datePath;
            Path uploadDir = Paths.get(fullUploadPath);
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }

            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String extension = getFileExtension(originalFilename);
            String newFileName = generateUniqueFileName() + extension;
            
            // 保存文件
            Path filePath = uploadDir.resolve(newFileName);
            Files.copy(file.getInputStream(), filePath);

            // 构建访问URL
            String fileUrl = "/api/upload/" + datePath + "/" + newFileName;

            // 返回结果
            response.put("success", true);
            response.put("message", "文件上传成功");
            response.put("originalName", originalFilename);
            response.put("fileName", newFileName);
            response.put("url", fileUrl);
            response.put("size", file.getSize());
            response.put("uploadTime", LocalDateTime.now().toString());

            return ResponseEntity.ok(response);

        } catch (IOException e) {
            response.put("success", false);
            response.put("message", "文件保存失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * 验证上传文件
     */
    private String validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            return "文件不能为空";
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            return "文件大小不能超过 " + (MAX_FILE_SIZE / 1024 / 1024) + "MB";
        }

        String filename = file.getOriginalFilename();
        if (filename == null || filename.trim().isEmpty()) {
            return "文件名不能为空";
        }

        String extension = getFileExtension(filename).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            return "不支持的文件格式，仅支持: " + String.join(", ", ALLOWED_EXTENSIONS);
        }

        return null;
    }

    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf("."));
    }

    /**
     * 生成唯一文件名
     */
    private String generateUniqueFileName() {
        return System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8);
    }

    /**
     * 访问上传的文件
     */
    @GetMapping("/{year}/{month}/{day}/{filename:.+}")
    public ResponseEntity<Resource> getFile(
            @PathVariable String year,
            @PathVariable String month, 
            @PathVariable String day,
            @PathVariable String filename) {
        
        System.out.println("=== 文件访问请求 ===");
        System.out.println("完整请求路径: /upload/" + year + "/" + month + "/" + day + "/" + filename);
        System.out.println("年份: " + year + ", 月份: " + month + ", 日期: " + day + ", 文件名: " + filename);
        
        try {
            Path filePath = Paths.get(uploadPath, year, month, day, filename).normalize();
            System.out.println("构建的文件路径: " + filePath.toString());
            
            // 安全检查
            Path uploadDir = Paths.get(uploadPath).normalize();
            System.out.println("上传目录路径: " + uploadDir.toString());
            if (!filePath.startsWith(uploadDir)) {
                System.out.println("安全检查失败: 文件路径不在上传目录内");
                return ResponseEntity.notFound().build();
            }

            if (!Files.exists(filePath) || !Files.isRegularFile(filePath)) {
                System.out.println("文件不存在或不是常规文件: " + filePath.toString());
                return ResponseEntity.notFound().build();
            }

            System.out.println("文件访问成功: " + filePath.toString());

            Resource resource = new FileSystemResource(filePath);
            String contentType = Files.probeContentType(filePath);
            if (contentType == null) {
                contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(contentType));
            
            if (contentType.startsWith("image/")) {
                headers.setCacheControl("public, max-age=31536000");
            }

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(resource);

        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 删除文件
     */
    @DeleteMapping("/delete")
    public ResponseEntity<Map<String, Object>> deleteFile(@RequestParam("url") String fileUrl) {
        Map<String, Object> response = new HashMap<>();

        try {
            // 从URL提取文件路径
            if (fileUrl.startsWith("/api/upload/")) {
                String relativePath = fileUrl.substring("/api/upload/".length());
                Path filePath = Paths.get(uploadPath, relativePath);
                
                if (Files.exists(filePath)) {
                    Files.delete(filePath);
                    response.put("success", true);
                    response.put("message", "文件删除成功");
                } else {
                    response.put("success", false);
                    response.put("message", "文件不存在");
                }
            } else {
                response.put("success", false);
                response.put("message", "无效的文件URL");
            }

            return ResponseEntity.ok(response);

        } catch (IOException e) {
            response.put("success", false);
            response.put("message", "文件删除失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * 获取上传配置信息
     */
    @GetMapping("/config")
    public ResponseEntity<Map<String, Object>> getUploadConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("maxFileSize", MAX_FILE_SIZE);
        config.put("maxFileSizeMB", MAX_FILE_SIZE / 1024 / 1024);
        config.put("allowedExtensions", ALLOWED_EXTENSIONS);
        config.put("uploadPath", uploadPath);
        
        return ResponseEntity.ok(config);
    }
}
