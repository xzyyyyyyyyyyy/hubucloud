package com.hubu.cloud.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.hubu.cloud.entity.Announcement;

@Repository
public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {
    
    /**
     * 查找所有已发布的公告（分页）
     */
    @Query("SELECT a FROM Announcement a WHERE a.status = 1 AND a.deleted = 0 " +
           "AND (a.effectiveStart IS NULL OR a.effectiveStart <= :now) " +
           "AND (a.effectiveEnd IS NULL OR a.effectiveEnd >= :now) " +
           "ORDER BY a.isPinned DESC, a.sortOrder DESC, a.publishedAt DESC")
    Page<Announcement> findPublishedAnnouncements(@Param("now") LocalDateTime now, Pageable pageable);
    
    /**
     * 查找所有已发布的公告（列表）
     */
    @Query("SELECT a FROM Announcement a WHERE a.status = 1 AND a.deleted = 0 " +
           "AND (a.effectiveStart IS NULL OR a.effectiveStart <= :now) " +
           "AND (a.effectiveEnd IS NULL OR a.effectiveEnd >= :now) " +
           "ORDER BY a.isPinned DESC, a.sortOrder DESC, a.publishedAt DESC")
    List<Announcement> findPublishedAnnouncementsList(@Param("now") LocalDateTime now);
    
    /**
     * 查找需要弹窗的公告
     */
    @Query("SELECT a FROM Announcement a WHERE a.status = 1 AND a.deleted = 0 AND a.isPopup = true " +
           "AND (a.effectiveStart IS NULL OR a.effectiveStart <= :now) " +
           "AND (a.effectiveEnd IS NULL OR a.effectiveEnd >= :now) " +
           "AND (a.popupDuration = 0 OR a.publishedAt >= :cutoffDate) " +
           "ORDER BY a.priority DESC, a.publishedAt DESC")
    List<Announcement> findPopupAnnouncements(@Param("now") LocalDateTime now, 
                                            @Param("cutoffDate") LocalDateTime cutoffDate);
    
    /**
     * 查找最新的弹窗公告（用于首次登录提示）
     */
    @Query("SELECT a FROM Announcement a WHERE a.status = 1 AND a.deleted = 0 AND a.isPopup = true " +
           "AND (a.effectiveStart IS NULL OR a.effectiveStart <= :now) " +
           "AND (a.effectiveEnd IS NULL OR a.effectiveEnd >= :now) " +
           "AND a.publishedAt >= :sinceDate " +
           "ORDER BY a.priority DESC, a.publishedAt DESC")
    List<Announcement> findRecentPopupAnnouncements(@Param("now") LocalDateTime now,
                                                   @Param("sinceDate") LocalDateTime sinceDate);
    
    /**
     * 根据类型查找公告
     */
    @Query("SELECT a FROM Announcement a WHERE a.status = 1 AND a.deleted = 0 " +
           "AND a.type = :type " +
           "AND (a.effectiveStart IS NULL OR a.effectiveStart <= :now) " +
           "AND (a.effectiveEnd IS NULL OR a.effectiveEnd >= :now) " +
           "ORDER BY a.isPinned DESC, a.sortOrder DESC, a.publishedAt DESC")
    Page<Announcement> findByType(@Param("type") String type, @Param("now") LocalDateTime now, Pageable pageable);
    
    /**
     * 根据优先级查找公告
     */
    @Query("SELECT a FROM Announcement a WHERE a.status = 1 AND a.deleted = 0 " +
           "AND a.priority = :priority " +
           "AND (a.effectiveStart IS NULL OR a.effectiveStart <= :now) " +
           "AND (a.effectiveEnd IS NULL OR a.effectiveEnd >= :now) " +
           "ORDER BY a.isPinned DESC, a.sortOrder DESC, a.publishedAt DESC")
    Page<Announcement> findByPriority(@Param("priority") String priority, @Param("now") LocalDateTime now, Pageable pageable);
    
    /**
     * 搜索公告（标题和内容）
     */
    @Query("SELECT a FROM Announcement a WHERE a.status = 1 AND a.deleted = 0 " +
           "AND (a.title LIKE %:keyword% OR a.content LIKE %:keyword% OR a.summary LIKE %:keyword%) " +
           "AND (a.effectiveStart IS NULL OR a.effectiveStart <= :now) " +
           "AND (a.effectiveEnd IS NULL OR a.effectiveEnd >= :now) " +
           "ORDER BY a.isPinned DESC, a.sortOrder DESC, a.publishedAt DESC")
    Page<Announcement> searchAnnouncements(@Param("keyword") String keyword, 
                                         @Param("now") LocalDateTime now, 
                                         Pageable pageable);
    
    /**
     * 查找置顶公告
     */
    @Query("SELECT a FROM Announcement a WHERE a.status = 1 AND a.deleted = 0 AND a.isPinned = true " +
           "AND (a.effectiveStart IS NULL OR a.effectiveStart <= :now) " +
           "AND (a.effectiveEnd IS NULL OR a.effectiveEnd >= :now) " +
           "ORDER BY a.sortOrder DESC, a.publishedAt DESC")
    List<Announcement> findPinnedAnnouncements(@Param("now") LocalDateTime now);
    
    /**
     * 管理端查询所有公告（包括草稿）
     */
    @Query("SELECT a FROM Announcement a WHERE a.deleted = 0 " +
           "ORDER BY a.createdAt DESC")
    Page<Announcement> findAllForAdmin(Pageable pageable);
    
    /**
     * 管理端根据状态查询
     */
    @Query("SELECT a FROM Announcement a WHERE a.deleted = 0 AND a.status = :status " +
           "ORDER BY a.createdAt DESC")
    Page<Announcement> findByStatusForAdmin(@Param("status") Integer status, Pageable pageable);
    
    /**
     * 管理端搜索公告
     */
    @Query("SELECT a FROM Announcement a WHERE a.deleted = 0 " +
           "AND (a.title LIKE %:keyword% OR a.content LIKE %:keyword% OR a.summary LIKE %:keyword%) " +
           "ORDER BY a.createdAt DESC")
    Page<Announcement> searchForAdmin(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * 根据ID查找未删除的公告
     */
    @Query("SELECT a FROM Announcement a WHERE a.id = :id AND a.deleted = 0")
    Optional<Announcement> findByIdAndNotDeleted(@Param("id") Long id);
    
    /**
     * 统计已发布的公告数量
     */
    @Query("SELECT COUNT(a) FROM Announcement a WHERE a.status = 1 AND a.deleted = 0")
    long countPublished();
    
    /**
     * 统计草稿公告数量
     */
    @Query("SELECT COUNT(a) FROM Announcement a WHERE a.status = 0 AND a.deleted = 0")
    long countDrafts();
    
    /**
     * 统计弹窗公告数量
     */
    @Query("SELECT COUNT(a) FROM Announcement a WHERE a.status = 1 AND a.deleted = 0 AND a.isPopup = true")
    long countPopupAnnouncements();
    
    /**
     * 增加查看次数
     */
    @Modifying
    @Query("UPDATE Announcement a SET a.viewCount = a.viewCount + 1, a.updatedAt = :now WHERE a.id = :id")
    void incrementViewCount(@Param("id") Long id, @Param("now") LocalDateTime now);
    
    /**
     * 增加阅读次数
     */
    @Modifying
    @Query("UPDATE Announcement a SET a.readCount = a.readCount + 1, a.updatedAt = :now WHERE a.id = :id")
    void incrementReadCount(@Param("id") Long id, @Param("now") LocalDateTime now);
    
    /**
     * 批量软删除
     */
    @Modifying
    @Query("UPDATE Announcement a SET a.deleted = 1, a.updatedAt = :now WHERE a.id IN :ids")
    void batchSoftDelete(@Param("ids") List<Long> ids, @Param("now") LocalDateTime now);
    
    /**
     * 批量更新状态
     */
    @Modifying
    @Query("UPDATE Announcement a SET a.status = :status, a.updatedAt = :now WHERE a.id IN :ids")
    void batchUpdateStatus(@Param("ids") List<Long> ids, @Param("status") Integer status, @Param("now") LocalDateTime now);
    
    /**
     * 批量发布
     */
    @Modifying
    @Query("UPDATE Announcement a SET a.status = 1, a.publishedAt = :now, a.updatedAt = :now WHERE a.id IN :ids")
    void batchPublish(@Param("ids") List<Long> ids, @Param("now") LocalDateTime now);
}
