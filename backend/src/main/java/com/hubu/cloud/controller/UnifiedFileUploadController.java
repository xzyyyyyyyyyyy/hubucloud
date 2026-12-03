package com.hubu.cloud.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.hubu.cloud.service.UnifiedImageService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 统一文件上传控制器
 */
@Tag(name = "文件上传", description = "统一文件上传接口")
@RestController
@RequestMapping("/upload")
public class UnifiedFileUploadController {

    @Autowired
    private UnifiedImageService unifiedImageService;

    /**
     * 单文件上传
     */
    @Operation(summary = "单文件上传", description = "上传单个图片文件")
    @PostMapping("/single")
    public ResponseEntity<Map<String, Object>> uploadSingle(@RequestParam("file") MultipartFile file) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String imageUrl = unifiedImageService.saveUploadedImage(file);
            
            response.put("success", true);
            response.put("message", "上传成功");
            response.put("url", imageUrl);
            response.put("originalName", file.getOriginalFilename());
            response.put("fileName", extractFileName(imageUrl));
            response.put("size", file.getSize());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "上传失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 多文件上传
     */
    @Operation(summary = "多文件上传", description = "批量上传多个图片文件")
    @PostMapping("/multiple")
    public ResponseEntity<Map<String, Object>> uploadMultiple(@RequestParam("files") MultipartFile[] files) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            java.util.List<Map<String, Object>> uploadedFiles = new java.util.ArrayList<>();
            
            for (MultipartFile file : files) {
                try {
                    String imageUrl = unifiedImageService.saveUploadedImage(file);
                    
                    Map<String, Object> fileInfo = new HashMap<>();
                    fileInfo.put("url", imageUrl);
                    fileInfo.put("originalName", file.getOriginalFilename());
                    fileInfo.put("fileName", extractFileName(imageUrl));
                    fileInfo.put("size", file.getSize());
                    fileInfo.put("success", true);
                    
                    uploadedFiles.add(fileInfo);
                    
                } catch (Exception e) {
                    Map<String, Object> fileInfo = new HashMap<>();
                    fileInfo.put("originalName", file.getOriginalFilename());
                    fileInfo.put("success", false);
                    fileInfo.put("message", e.getMessage());
                    
                    uploadedFiles.add(fileInfo);
                }
            }
            
            response.put("success", true);
            response.put("message", "批量上传完成");
            response.put("uploadedFiles", uploadedFiles);
            response.put("totalCount", uploadedFiles.size());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "批量上传失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 删除文件
     */
    @Operation(summary = "删除文件", description = "根据URL删除图片文件")
    @DeleteMapping("/delete")
    public ResponseEntity<Map<String, Object>> deleteFile(@RequestParam("url") String fileUrl) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean deleted = unifiedImageService.deleteImage(fileUrl);
            
            if (deleted) {
                response.put("success", true);
                response.put("message", "文件删除成功");
            } else {
                response.put("success", false);
                response.put("message", "文件不存在或删除失败");
            }
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "删除失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取上传配置信息
     */
    @Operation(summary = "获取上传配置", description = "获取文件上传的配置信息")
    @GetMapping("/config")
    public ResponseEntity<Map<String, Object>> getUploadConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("maxFileSize", 10 * 1024 * 1024L); // 10MB
        config.put("maxFileSizeMB", 10);
        config.put("allowedExtensions", java.util.List.of("jpg", "jpeg", "png", "gif", "webp", "bmp"));
        
        return ResponseEntity.ok(config);
    }

    /**
     * 从URL中提取文件名
     */
    private String extractFileName(String url) {
        if (url != null && url.contains("/")) {
            return url.substring(url.lastIndexOf("/") + 1);
        }
        return url;
    }
}
