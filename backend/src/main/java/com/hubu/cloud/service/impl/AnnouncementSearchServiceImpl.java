package com.hubu.cloud.service.impl;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.hubu.cloud.entity.Announcement;
import com.hubu.cloud.repository.AnnouncementRepository;
import com.hubu.cloud.service.AnnouncementSearchService;

@Service
public class AnnouncementSearchServiceImpl implements AnnouncementSearchService {

    @Autowired
    private AnnouncementRepository announcementRepository;

    @Override
    public Page<Announcement> search(String keyword, Pageable pageable) {
        // 使用仓库的搜索方法，搜索标题、内容和摘要
        return announcementRepository.searchAnnouncements(keyword, LocalDateTime.now(), pageable);
    }
}
