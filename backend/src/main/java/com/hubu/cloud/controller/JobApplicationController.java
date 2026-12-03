package com.hubu.cloud.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hubu.cloud.common.Result;
import com.hubu.cloud.entity.JobApplication;
import com.hubu.cloud.service.JobApplicationService;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/job/apply")
public class JobApplicationController {
    @Autowired
    private JobApplicationService service;

    @Operation(summary = "申请兼职", description = "用户申请兼职岗位")
    @PostMapping
    public Result<JobApplication> apply(@RequestBody JobApplication application) {
        JobApplication result = service.apply(application);
        return Result.success(result);
    }

    @Operation(summary = "按岗位查询申请", description = "根据兼职岗位ID获取所有申请记录")
    @GetMapping("/byJob/{jobId}")
    public Result<List<JobApplication>> listByJob(@PathVariable Long jobId) {
        List<JobApplication> applications = service.listByJob(jobId);
        return Result.success(applications);
    }

    @Operation(summary = "按用户查询申请", description = "根据用户ID获取所有兼职申请记录")
    @GetMapping("/byUser/{userId}")
    public Result<List<JobApplication>> listByUser(@PathVariable Long userId) {
        List<JobApplication> applications = service.listByUser(userId);
        return Result.success(applications);
    }

    @Operation(summary = "撤回申请", description = "用户撤回兼职申请")
    @DeleteMapping("/{applicationId}")
    public Result<Void> withdraw(@PathVariable Long applicationId) {
        service.withdraw(applicationId);
        return Result.success();
    }
}
