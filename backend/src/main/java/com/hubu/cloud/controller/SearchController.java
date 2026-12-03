package com.hubu.cloud.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hubu.cloud.common.PageResult;
import com.hubu.cloud.common.Result;
import com.hubu.cloud.dto.SearchParamsDTO;
import com.hubu.cloud.entity.SearchResult;
import com.hubu.cloud.service.SearchService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 搜索功能控制器
 * 支持湖大萧云云平台的全局搜索功能
 */
@RestController
@RequestMapping("/search")
@Tag(name = "搜索管理", description = "全局搜索功能API")

public class SearchController {
    private final SearchService searchService;

    @Autowired
    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @Operation(summary = "综合搜索", description = "搜索所有类型的内容")
    @GetMapping("/all")
    public Result<PageResult<SearchResult>> searchAll(SearchParamsDTO params) {
        PageResult<SearchResult> results = searchService.searchAll(params);
        return Result.success(results);
    }

    @Operation(summary = "搜索功能模块", description = "搜索平台功能和服务")
    @GetMapping("/functions")
    public Result<PageResult<SearchResult>> searchFunctions(SearchParamsDTO params) {
        PageResult<SearchResult> results = searchService.searchFunctions(params);
        return Result.success(results);
    }

    @Operation(summary = "搜索论坛帖子", description = "搜索湖大论坛中的帖子")
    @GetMapping("/posts")
    public Result<PageResult<SearchResult>> searchPosts(SearchParamsDTO params) {
        PageResult<SearchResult> results = searchService.searchPosts(params);
        return Result.success(results);
    }

    @Operation(summary = "搜索活动", description = "搜索校园活动信息")
    @GetMapping("/activities")
    public Result<PageResult<SearchResult>> searchActivities(SearchParamsDTO params) {
        PageResult<SearchResult> results = searchService.searchActivities(params);
        return Result.success(results);
    }

    @Operation(summary = "搜索公告", description = "搜索平台公告信息")
    @GetMapping("/announcements")
    public Result<PageResult<SearchResult>> searchAnnouncements(SearchParamsDTO params) {
        PageResult<SearchResult> results = searchService.searchAnnouncements(params);
        return Result.success(results);
    }

    @Operation(summary = "获取搜索建议", description = "根据关键词获取搜索建议")
    @GetMapping("/suggestions")
    public Result<List<String>> getSearchSuggestions(@RequestParam String keyword) {
        List<String> suggestions = searchService.getSearchSuggestions(keyword);
        return Result.success(suggestions);
    }

    @Operation(summary = "获取热门搜索", description = "获取平台热门搜索关键词")
    @GetMapping("/hot")
    public Result<List<String>> getHotSearches() {
        List<String> hotSearches = searchService.getHotSearches();
        return Result.success(hotSearches);
    }

    @Operation(summary = "保存搜索历史", description = "保存用户搜索历史")
    @PostMapping("/history")
    public Result<Void> saveSearchHistory(@RequestBody SearchHistoryRequest request) {
        searchService.saveSearchHistory(request.getKeyword());
        return Result.success();
    }

    @Operation(summary = "获取搜索历史", description = "获取用户搜索历史")
    @GetMapping("/history")
    public Result<List<String>> getSearchHistory() {
        List<String> history = searchService.getSearchHistory();
        return Result.success(history);
    }

    @Operation(summary = "删除搜索历史", description = "删除指定或全部搜索历史")
    @DeleteMapping("/history/{keyword}")
    public Result<Void> deleteSearchHistory(@PathVariable(required = false) String keyword) {
        if (keyword != null) {
            searchService.deleteSearchHistory(keyword);
        } else {
            searchService.clearSearchHistory();
        }
        return Result.success();
    }

    @Operation(summary = "删除所有搜索历史", description = "清空用户所有搜索历史")
    @DeleteMapping("/history")
    public Result<Void> clearSearchHistory() {
        searchService.clearSearchHistory();
        return Result.success();
    }

    @Operation(summary = "增加搜索计数", description = "统计搜索关键词热度")
    @PostMapping("/count")
    public Result<Void> incrementSearchCount(@RequestBody SearchCountRequest request) {
        searchService.incrementSearchCount(request.getKeyword());
        return Result.success();
    }

    /**
     * 搜索历史请求体
     */
    public static class SearchHistoryRequest {
        private String keyword;

        public String getKeyword() {
            return keyword;
        }

        public void setKeyword(String keyword) {
            this.keyword = keyword;
        }
    }

    /**
     * 搜索计数请求体
     */
    public static class SearchCountRequest {
        private String keyword;

        public String getKeyword() {
            return keyword;
        }

        public void setKeyword(String keyword) {
            this.keyword = keyword;
        }
    }
}
