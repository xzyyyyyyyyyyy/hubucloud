package com.hubu.cloud.service;

import com.hubu.cloud.entity.Announcement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AnnouncementSearchService {
    Page<Announcement> search(String keyword, Pageable pageable);
}
