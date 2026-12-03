package com.hubu.cloud.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.hubu.cloud.entity.LostFound;

public interface LostFoundService {
    LostFound publish(LostFound lostFound);
    Page<LostFound> list(Pageable pageable);
    Page<LostFound> listByCategory(String category, Pageable pageable);
    Page<LostFound> listByType(Integer type, Pageable pageable);
    List<LostFound> listByCategory(String category);
    List<LostFound> listByType(Integer type);
    List<LostFound> listByStatus(Integer status);
    LostFound getById(Long id);
    LostFound claim(Long id);
    LostFound markAsReturned(Long id);
    LostFound close(Long id);
    LostFound update(LostFound lostFound);
    void delete(Long id);
    List<LostFound> getLatest(int limit);
    List<LostFound> getUrgent(int limit);
}
