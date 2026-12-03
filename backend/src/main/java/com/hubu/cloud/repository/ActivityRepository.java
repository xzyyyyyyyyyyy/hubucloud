package com.hubu.cloud.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.hubu.cloud.entity.Activity;

/**
 * 活动Repository
 */
@Repository
public interface ActivityRepository extends JpaRepository<Activity, Long> {
    
    /**
     * 根据状态和删除标记查询活动
     */
    Page<Activity> findByStatusAndDeleted(Integer status, Integer deleted, Pageable pageable);
    
    /**
     * 根据分类查询活动
     */
    Page<Activity> findByCategoryAndStatusAndDeleted(String category, Integer status, Integer deleted, Pageable pageable);
    
    /**
     * 查询精选活动
     */
    Page<Activity> findByIsFeaturedAndStatusAndDeleted(Boolean isFeatured, Integer status, Integer deleted, Pageable pageable);
    
    /**
     * 查询热门活动
     */
    Page<Activity> findByIsHotAndStatusAndDeleted(Boolean isHot, Integer status, Integer deleted, Pageable pageable);
    
    /**
     * 根据关键词搜索活动
     */
    @Query("SELECT a FROM Activity a WHERE (a.title LIKE %:keyword% OR a.description LIKE %:keyword% OR a.organizer LIKE %:keyword%) AND a.status = :status AND a.deleted = :deleted")
    Page<Activity> findByKeywordAndStatusAndDeleted(@Param("keyword") String keyword, @Param("status") Integer status, @Param("deleted") Integer deleted, Pageable pageable);
    
    /**
     * 查询指定时间段内的活动
     */
    @Query("SELECT a FROM Activity a WHERE a.startTime >= :startTime AND a.endTime <= :endTime AND a.status = :status AND a.deleted = :deleted")
    Page<Activity> findByTimePeriodAndStatusAndDeleted(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime, @Param("status") Integer status, @Param("deleted") Integer deleted, Pageable pageable);
    
    /**
     * 查询今日活动
     */
    @Query("SELECT a FROM Activity a WHERE DATE(a.startTime) = DATE(:date) AND a.status = :status AND a.deleted = :deleted")
    List<Activity> findTodayActivities(@Param("date") LocalDateTime date, @Param("status") Integer status, @Param("deleted") Integer deleted);
    
    /**
     * 查询即将开始的活动
     */
    @Query("SELECT a FROM Activity a WHERE a.startTime > :now AND a.startTime <= :endTime AND a.status = :status AND a.deleted = :deleted ORDER BY a.startTime ASC")
    List<Activity> findUpcomingActivities(@Param("now") LocalDateTime now, @Param("endTime") LocalDateTime endTime, @Param("status") Integer status, @Param("deleted") Integer deleted, Pageable pageable);
    
    /**
     * 查询正在进行的活动
     */
    @Query("SELECT a FROM Activity a WHERE a.startTime <= :now AND a.endTime >= :now AND a.status = :status AND a.deleted = :deleted")
    List<Activity> findOngoingActivities(@Param("now") LocalDateTime now, @Param("status") Integer status, @Param("deleted") Integer deleted);
    
    /**
     * 根据创建者查询活动
     */
    Page<Activity> findByCreatedByAndDeleted(Long createdBy, Integer deleted, Pageable pageable);
    
    /**
     * 统计活动数量
     */
    Long countByStatusAndDeleted(Integer status, Integer deleted);
    
    /**
     * 统计分类活动数量
     */
    Long countByCategoryAndStatusAndDeleted(String category, Integer status, Integer deleted);
    
    /**
     * 查询活动详情（包含浏览次数更新）
     */
    Optional<Activity> findByIdAndStatusAndDeleted(Long id, Integer status, Integer deleted);
    
    /**
     * 查询热门活动（按浏览次数和参与人数排序）
     */
    @Query("SELECT a FROM Activity a WHERE a.status = :status AND a.deleted = :deleted ORDER BY a.viewCount DESC, a.participantCount DESC")
    List<Activity> findPopularActivities(@Param("status") Integer status, @Param("deleted") Integer deleted, Pageable pageable);
    
    /**
     * 根据删除标记查询所有活动（管理员用）
     */
    Page<Activity> findByDeleted(Integer deleted, Pageable pageable);
    // 统计查询方法
    long countByStatusAndDeleted(int status, int deleted);
    
    long countByIsFeaturedAndDeleted(boolean isFeatured, int deleted);
    
    long countByCreatedAtBetweenAndDeleted(LocalDateTime start, LocalDateTime end, int deleted);
}
