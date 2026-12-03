package com.hubu.cloud.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hubu.cloud.entity.Job;
import com.hubu.cloud.service.JobService;

/**
 * 兼职管理员控制器 - 管理兼职信息和统计
 */
@RestController
@RequestMapping("/admin")
public class JobAdminController {

    @Autowired
    private JobService jobService;

    /**
     * 获取兼职统计信息
     */
    @GetMapping("/jobs/statistics")
    public ResponseEntity<java.util.Map<String, Object>> getJobStatistics() {
        try {
            java.util.Map<String, Object> stats = new java.util.HashMap<>();
            
            // 获取所有兼职数据进行统计
            Page<Job> allJobs = jobService.list(PageRequest.of(0, 10000), null, null, null, null);
            java.util.List<Job> jobs = allJobs.getContent();
            
            // 总兼职数
            stats.put("totalJobs", jobs.size());
            
            // 按状态统计
            long activeJobs = jobs.stream().filter(job -> Integer.valueOf(1).equals(job.getStatus())).count();
            long pendingJobs = jobs.stream().filter(job -> Integer.valueOf(0).equals(job.getStatus())).count();
            long pausedJobs = jobs.stream().filter(job -> Integer.valueOf(2).equals(job.getStatus())).count();
            long endedJobs = jobs.stream().filter(job -> Integer.valueOf(3).equals(job.getStatus())).count();
            
            stats.put("activeJobs", activeJobs);
            stats.put("pendingJobs", pendingJobs);
            stats.put("pausedJobs", pausedJobs);
            stats.put("endedJobs", endedJobs);
            
            // 总申请数
            int totalApplications = jobs.stream().mapToInt(job -> {
                Integer applicants = job.getCurrentApplicants();
                return applicants != null ? applicants : 0;
            }).sum();
            stats.put("totalApplications", totalApplications);
            
            // 按类别统计
            java.util.Map<String, Long> categories = new java.util.HashMap<>();
            java.util.Map<String, Long> categoryMap = jobs.stream()
                .filter(job -> job.getCategory() != null)
                .collect(java.util.stream.Collectors.groupingBy(Job::getCategory, java.util.stream.Collectors.counting()));
            categories.putAll(categoryMap);
            stats.put("categories", categories);
            
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 获取兼职列表（管理员视图）
     */
    @GetMapping("/jobs")
    public ResponseEntity<Page<Job>> getAdminJobs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "publishTime") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String workLocation,
            @RequestParam(required = false) String salaryRange
    ) {
        try {
            // 处理前端传递的字段名，转换为实体对应的字段名
            if ("createTime".equals(sortBy)) {
                sortBy = "publishTime";
            }
            
            Sort sort = Sort.by(sortDir.equals("desc") ? Sort.Direction.DESC : Sort.Direction.ASC, sortBy);
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<Job> jobs = jobService.list(pageable, keyword, category, workLocation, salaryRange);
            
            return ResponseEntity.ok(jobs);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }
}
