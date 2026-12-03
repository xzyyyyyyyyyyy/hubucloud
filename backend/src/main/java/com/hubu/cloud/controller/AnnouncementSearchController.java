package com.hubu.cloud.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hubu.cloud.entity.Announcement;
import com.hubu.cloud.service.AnnouncementSearchService;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/announcement/search")
public class AnnouncementSearchController {
    @Autowired
    private AnnouncementSearchService searchService;

    @Operation(summary = "公告搜索", description = "根据关键词分页搜索公告信息")
    @GetMapping
    public Page<Announcement> search(@RequestParam String keyword, @RequestParam int page, @RequestParam int size) {
        return searchService.search(keyword, PageRequest.of(page, size));
    }
}
