package com.hubu.cloud.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hubu.cloud.annotation.RequireAdmin;
import com.hubu.cloud.common.PageResult;
import com.hubu.cloud.common.Result;
import com.hubu.cloud.entity.Job;
import com.hubu.cloud.service.JobService;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/job")
public class JobController {
    private final JobService service;

    @Autowired
    public JobController(JobService service) {
        this.service = service;
    }

    @Operation(summary = "发布兼职", description = "发布一条新的兼职岗位")
    @PostMapping("/publish")
    public Result<Job> publish(@RequestBody Job job) {
        Job publishedJob = service.publish(job);
        return Result.success(publishedJob);
    }

    @Operation(summary = "兼职列表", description = "分页获取兼职岗位列表")
    @GetMapping("/list")
    public Result<PageResult<Job>> list(
            @RequestParam(name = "current", defaultValue = "1") int current,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "category", required = false) String category,
            @RequestParam(name = "workLocation", required = false) String workLocation,
            @RequestParam(name = "salaryRange", required = false) String salaryRange
    ) {
        // 前端传的是从1开始的页码，Spring Data JPA是从0开始的
        Page<Job> page = service.list(PageRequest.of(current - 1, size), keyword, category, workLocation, salaryRange);
        PageResult<Job> pageResult = PageResult.of(page);
        return Result.success(pageResult);
    }

    @Operation(summary = "获取兼职详情", description = "根据ID获取兼职岗位详细信息")
    @GetMapping("/{id}")
    public Result<Job> getById(@PathVariable Long id) {
        Job job = service.getById(id);
        return Result.success(job);
    }

    @Operation(summary = "热门兼职", description = "获取热门兼职岗位列表")
    @GetMapping("/hot")
    public Result<List<Job>> getHotJobs(@RequestParam(name = "limit", defaultValue = "8") int limit) {
        List<Job> hotJobs = service.getHotJobs(limit);
        return Result.success(hotJobs);
    }

    @Operation(summary = "推荐兼职", description = "为用户推荐兼职岗位")
    @GetMapping("/recommend")
    public Result<List<Job>> getRecommendJobs(
            @RequestParam(name = "userId", required = false) Long userId,
            @RequestParam(name = "limit", defaultValue = "10") int limit) {
        List<Job> recommendJobs = service.getRecommendJobs(userId, limit);
        return Result.success(recommendJobs);
    }

    // 管理员端点
    @RequireAdmin
    @Operation(summary = "更新兼职", description = "管理员更新兼职信息")
    @PutMapping("/{id}")
    public Result<Job> update(@PathVariable Long id, @RequestBody Job job) {
        job.setId(id);
        Job updatedJob = service.update(job);
        if (updatedJob != null) {
            return Result.success(updatedJob);
        } else {
            return Result.error("兼职不存在");
        }
    }

    @RequireAdmin
    @Operation(summary = "删除兼职", description = "管理员删除兼职")
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        service.delete(id);
        return Result.success("删除成功");
    }

    @RequireAdmin
    @Operation(summary = "更新兼职状态", description = "管理员更新兼职状态")
    @PutMapping("/{id}/status")
    public Result<String> updateStatus(@PathVariable Long id, @RequestParam int status) {
        service.updateStatus(id, status);
        return Result.success("状态更新成功");
    }
}
