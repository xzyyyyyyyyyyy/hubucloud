package com.hubu.cloud.controller;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hubu.cloud.entity.Announcement;
import com.hubu.cloud.service.AnnouncementService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "公告管理-管理端", description = "管理员公告管理相关接口")
@RestController
@RequestMapping("/admin/announcements")
public class AnnouncementAdminController {
    
    private final AnnouncementService announcementService;
    
    public AnnouncementAdminController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    @Operation(summary = "获取公告管理列表", description = "管理端分页获取所有公告（包括草稿）")
    @GetMapping
    public ResponseEntity<Page<Announcement>> getAnnouncementsForAdmin(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        
        PageRequest pageRequest = PageRequest.of(page, size);
        Page<Announcement> announcements;
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            announcements = announcementService.searchAnnouncementsForAdmin(keyword, pageRequest);
        } else if (status != null) {
            announcements = announcementService.getAnnouncementsByStatusForAdmin(status, pageRequest);
        } else {
            announcements = announcementService.getAllAnnouncementsForAdmin(pageRequest);
        }
        
        return ResponseEntity.ok(announcements);
    }

    @Operation(summary = "获取公告详情", description = "管理端根据ID获取公告详细信息")
    @GetMapping("/{id}")
    public ResponseEntity<Announcement> getAnnouncementById(@PathVariable Long id) {
        Announcement announcement = announcementService.getAnnouncementById(id);
        if (announcement != null) {
            return ResponseEntity.ok(announcement);
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "创建公告", description = "创建新的公告")
    @PostMapping
    public ResponseEntity<Announcement> createAnnouncement(@Valid @RequestBody Announcement announcement) {
        try {
            System.out.println("接收到创建公告请求: " + announcement.getTitle());
            System.out.println("公告内容长度: " + (announcement.getContent() != null ? announcement.getContent().length() : 0));
            System.out.println("封面图片: " + (announcement.getCoverImage() != null ? announcement.getCoverImage().substring(0, Math.min(50, announcement.getCoverImage().length())) + "..." : "null"));
            
            Announcement created = announcementService.createAnnouncement(announcement);
            System.out.println("公告创建成功，ID: " + created.getId());
            return ResponseEntity.ok(created);
        } catch (Exception e) {
            System.err.println("创建公告失败: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @Operation(summary = "更新公告", description = "更新现有公告")
    @PutMapping("/{id}")
    public ResponseEntity<Announcement> updateAnnouncement(
            @PathVariable Long id,
            @Valid @RequestBody Announcement announcement) {
        announcement.setId(id);
        Announcement updated = announcementService.updateAnnouncement(announcement);
        return ResponseEntity.ok(updated);
    }

    @Operation(summary = "删除公告", description = "软删除公告")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAnnouncement(@PathVariable Long id) {
        announcementService.deleteAnnouncement(id);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "发布公告", description = "将草稿状态的公告发布")
    @PostMapping("/{id}/publish")
    public ResponseEntity<Void> publishAnnouncement(@PathVariable Long id) {
        announcementService.publishAnnouncement(id);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "撤回公告", description = "撤回已发布的公告")
    @PostMapping("/{id}/withdraw")
    public ResponseEntity<Void> withdrawAnnouncement(@PathVariable Long id) {
        announcementService.withdrawAnnouncement(id);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "批量删除公告", description = "批量软删除多个公告")
    @DeleteMapping("/batch")
    public ResponseEntity<Void> batchDeleteAnnouncements(@RequestBody List<Long> ids) {
        announcementService.batchDeleteAnnouncements(ids);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "批量更新状态", description = "批量更新公告状态")
    @PutMapping("/batch/status")
    public ResponseEntity<Void> batchUpdateStatus(
            @RequestBody List<Long> ids,
            @RequestParam Integer status) {
        announcementService.batchUpdateStatus(ids, status);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "批量发布公告", description = "批量发布多个公告")
    @PostMapping("/batch/publish")
    public ResponseEntity<Void> batchPublishAnnouncements(@RequestBody List<Long> ids) {
        announcementService.batchPublishAnnouncements(ids);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "获取公告统计", description = "获取公告统计信息")
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Long>> getAnnouncementStatistics() {
        Map<String, Long> statistics = announcementService.getAnnouncementStatistics();
        return ResponseEntity.ok(statistics);
    }

    @Operation(summary = "获取公告状态列表", description = "获取所有可用的公告状态")
    @GetMapping("/statuses")
    public ResponseEntity<Map<Integer, String>> getStatuses() {
        Map<Integer, String> statuses = Map.of(
            0, "草稿",
            1, "已发布",
            2, "已撤回"
        );
        return ResponseEntity.ok(statuses);
    }
    
    @Operation(summary = "获取公告类型列表", description = "获取所有可用的公告类型")
    @GetMapping("/types")
    public ResponseEntity<Map<String, String>> getTypes() {
        Map<String, String> types = Map.of(
            "system", "系统公告",
            "event", "活动公告",
            "notice", "通知公告",
            "maintenance", "维护公告"
        );
        return ResponseEntity.ok(types);
    }
    
    @Operation(summary = "获取优先级列表", description = "获取所有可用的优先级")
    @GetMapping("/priorities")
    public ResponseEntity<Map<String, String>> getPriorities() {
        Map<String, String> priorities = Map.of(
            "high", "高",
            "medium", "中",
            "low", "低"
        );
        return ResponseEntity.ok(priorities);
    }
    
    @Operation(summary = "获取目标受众列表", description = "获取所有可用的目标受众")
    @GetMapping("/target-audiences")
    public ResponseEntity<Map<String, String>> getTargetAudiences() {
        Map<String, String> audiences = Map.of(
            "all", "全部用户",
            "students", "学生",
            "bluecard", "黑卡用户"
        );
        return ResponseEntity.ok(audiences);
    }
}
