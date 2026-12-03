package com.hubu.cloud.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.hubu.cloud.entity.Job;

public interface JobService {
    Job publish(Job job);
    Page<Job> list(Pageable pageable);
    Page<Job> list(Pageable pageable, String keyword, String category, String workLocation, String salaryRange);
    Job getById(Long id);
    List<Job> getHotJobs(int limit);
    List<Job> getRecommendJobs(Long userId, int limit);
    Job update(Job job);
    void delete(Long id);
    void updateStatus(Long id, int status);
}
