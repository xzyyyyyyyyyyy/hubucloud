package com.hubu.cloud.repository;

import com.hubu.cloud.entity.Job;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobRepository extends JpaRepository<Job, Long> {
    Page<Job> findByTitleContainingOrDescriptionContaining(String title, String description, Pageable pageable);
}
