package com.hubu.cloud.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hubu.cloud.entity.Announcement;
import com.hubu.cloud.service.AnnouncementService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "公告管理", description = "用户端公告相关接口")
@RestController
@RequestMapping("/announcements")
public class AnnouncementController {
    
    private final AnnouncementService announcementService;
    
    public AnnouncementController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    @Operation(summary = "获取公告列表", description = "分页获取已发布的公告列表")
    @GetMapping
    public ResponseEntity<Page<Announcement>> getAnnouncements(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String keyword) {
        
        PageRequest pageRequest = PageRequest.of(page, size);
        Page<Announcement> announcements;
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            announcements = announcementService.searchAnnouncements(keyword, pageRequest);
        } else if (type != null && !type.trim().isEmpty()) {
            announcements = announcementService.getAnnouncementsByType(type, pageRequest);
        } else if (priority != null && !priority.trim().isEmpty()) {
            announcements = announcementService.getAnnouncementsByPriority(priority, pageRequest);
        } else {
            announcements = announcementService.getPublishedAnnouncements(pageRequest);
        }
        
        return ResponseEntity.ok(announcements);
    }

    @Operation(summary = "获取公告详情", description = "根据ID获取公告详细信息并增加查看次数")
    @GetMapping("/{id}")
    public ResponseEntity<Announcement> getAnnouncementById(@PathVariable Long id) {
        Announcement announcement = announcementService.getAnnouncementById(id);
        if (announcement != null) {
            // 增加查看次数
            announcementService.incrementViewCount(id);
            return ResponseEntity.ok(announcement);
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "获取置顶公告", description = "获取所有置顶公告")
    @GetMapping("/pinned")
    public ResponseEntity<List<Announcement>> getPinnedAnnouncements() {
        List<Announcement> pinnedAnnouncements = announcementService.getPinnedAnnouncements();
        return ResponseEntity.ok(pinnedAnnouncements);
    }

    @Operation(summary = "获取弹窗公告", description = "获取需要弹窗显示的公告")
    @GetMapping("/popup")
    public ResponseEntity<List<Announcement>> getPopupAnnouncements() {
        List<Announcement> popupAnnouncements = announcementService.getPopupAnnouncements();
        return ResponseEntity.ok(popupAnnouncements);
    }

    @Operation(summary = "获取最新弹窗公告", description = "获取指定时间以来的弹窗公告（用于首次登录提示）")
    @GetMapping("/popup/recent")
    public ResponseEntity<List<Announcement>> getRecentPopupAnnouncements(
            @RequestParam(defaultValue = "24") int hours) {
        List<Announcement> recentPopupAnnouncements = announcementService.getRecentPopupAnnouncements(hours);
        return ResponseEntity.ok(recentPopupAnnouncements);
    }

    @Operation(summary = "标记公告为已读", description = "标记用户已读公告，增加已读次数")
    @PostMapping("/{id}/read")
    public ResponseEntity<Void> markAsRead(@PathVariable Long id) {
        announcementService.incrementReadCount(id);
        return ResponseEntity.ok().build();
    }
    
    @Operation(summary = "获取公告类型列表", description = "获取所有可用的公告类型")
    @GetMapping("/types")
    public ResponseEntity<List<String>> getAnnouncementTypes() {
        List<String> types = List.of("system", "event", "notice", "maintenance");
        return ResponseEntity.ok(types);
    }
    
    @Operation(summary = "获取优先级列表", description = "获取所有可用的优先级")
    @GetMapping("/priorities")
    public ResponseEntity<List<String>> getPriorities() {
        List<String> priorities = List.of("high", "medium", "low");
        return ResponseEntity.ok(priorities);
    }
}
