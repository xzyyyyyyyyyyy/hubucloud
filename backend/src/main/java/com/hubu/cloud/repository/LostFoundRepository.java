package com.hubu.cloud.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.hubu.cloud.entity.LostFound;

public interface LostFoundRepository extends JpaRepository<LostFound, Long> {
    List<LostFound> findByCategory(String category);
    List<LostFound> findByType(Integer type);
    Page<LostFound> findByCategory(String category, org.springframework.data.domain.Pageable pageable);
    Page<LostFound> findByType(Integer type, org.springframework.data.domain.Pageable pageable);
    List<LostFound> findByStatus(Integer status);
    
    // 获取最新的失物招领信息
    @Query("SELECT l FROM LostFound l ORDER BY l.publishTime DESC")
    List<LostFound> findLatestLostFound(Pageable pageable);
    
    // 获取紧急失物招领信息
    @Query("SELECT l FROM LostFound l WHERE l.isUrgent = true ORDER BY l.publishTime DESC")
    List<LostFound> findUrgentLostFound(Pageable pageable);
}
