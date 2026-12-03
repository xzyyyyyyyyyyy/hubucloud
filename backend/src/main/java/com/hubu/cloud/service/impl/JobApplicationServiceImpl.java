package com.hubu.cloud.service.impl;

import com.hubu.cloud.entity.JobApplication;
import com.hubu.cloud.repository.JobApplicationRepository;
import com.hubu.cloud.service.JobApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class JobApplicationServiceImpl implements JobApplicationService {
    @Autowired
    private JobApplicationRepository repository;

    @Override
    public JobApplication apply(JobApplication application) {
        application.setApplyTime(LocalDateTime.now());
        application.setStatus(0); // 默认待处理
        return repository.save(application);
    }

    @Override
    public List<JobApplication> listByJob(Long jobId) {
        return repository.findByJobId(jobId);
    }

    @Override
    public List<JobApplication> listByUser(Long userId) {
        return repository.findByUserId(userId);
    }

    @Override
    public void withdraw(Long applicationId) {
        repository.deleteById(applicationId);
    }
}
