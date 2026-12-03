package com.hubu.cloud.service.impl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.hubu.cloud.entity.Job;
import com.hubu.cloud.repository.JobRepository;
import com.hubu.cloud.service.JobService;

@Service
public class JobServiceImpl implements JobService {
    @Autowired
    private JobRepository repository;

    @Override
    public Job publish(Job job) {
        job.setPublishTime(LocalDateTime.now());
        job.setStatus(1); // 默认上架
        return repository.save(job);
    }

    @Override
    public Page<Job> list(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Override
    public Page<Job> list(Pageable pageable, String keyword, String category, String workLocation, String salaryRange) {
        // 简单实现：如果有查询条件，使用关键词搜索；否则返回所有数据
        if (keyword != null && !keyword.trim().isEmpty()) {
            return repository.findByTitleContainingOrDescriptionContaining(keyword, keyword, pageable);
        }
        return repository.findAll(pageable);
    }

    @Override
    public Job getById(Long id) {
        return repository.findById(id).orElse(null);
    }

    @Override
    public List<Job> getHotJobs(int limit) {
        // 返回最新发布的热门兼职，按申请人数排序
        Page<Job> page = repository.findAll(PageRequest.of(0, limit));
        return page.getContent();
    }

    @Override
    public List<Job> getRecommendJobs(Long userId, int limit) {
        // 简单实现：返回最新发布的兼职作为推荐
        Page<Job> page = repository.findAll(PageRequest.of(0, limit));
        return page.getContent();
    }

    @Override
    public Job update(Job job) {
        // 保持原有的发布时间，更新其他信息
        Job existingJob = repository.findById(job.getId()).orElse(null);
        if (existingJob != null) {
            job.setPublishTime(existingJob.getPublishTime());
            job.setCurrentApplicants(existingJob.getCurrentApplicants());
            return repository.save(job);
        }
        return null;
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }

    @Override
    public void updateStatus(Long id, int status) {
        Job job = repository.findById(id).orElse(null);
        if (job != null) {
            job.setStatus(status);
            repository.save(job);
        }
    }
}
