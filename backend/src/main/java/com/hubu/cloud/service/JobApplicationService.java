package com.hubu.cloud.service;

import com.hubu.cloud.entity.JobApplication;
import java.util.List;

public interface JobApplicationService {
    JobApplication apply(JobApplication application);
    List<JobApplication> listByJob(Long jobId);
    List<JobApplication> listByUser(Long userId);
    void withdraw(Long applicationId);
}
