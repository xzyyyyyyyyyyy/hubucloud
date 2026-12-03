package com.hubu.cloud.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.hubu.cloud.entity.ShopReview;

/**
 * 商铺评价Repository
 */
@Repository
public interface ShopReviewRepository extends JpaRepository<ShopReview, Long> {
    
    /**
     * 分页查询商铺的已通过审核的评价
     */
    Page<ShopReview> findByShopIdAndStatusAndDeletedOrderByCreatedAtDesc(
            Long shopId, Integer status, Integer deleted, Pageable pageable);
    
    /**
     * 查询商铺的所有已通过审核的评价
     */
    List<ShopReview> findByShopIdAndStatusAndDeletedOrderByCreatedAtDesc(
            Long shopId, Integer status, Integer deleted);
    
    /**
     * 查询用户对某商铺的评价
     */
    Optional<ShopReview> findByShopIdAndUserIdAndDeleted(Long shopId, Long userId, Integer deleted);
    
    /**
     * 检查用户是否已评价过该商铺
     */
    boolean existsByShopIdAndUserIdAndDeleted(Long shopId, Long userId, Integer deleted);
    
    /**
     * 计算商铺的平均评分
     */
    @Query("SELECT AVG(sr.rating) FROM ShopReview sr WHERE sr.shopId = :shopId AND sr.status = :status " +
           "AND sr.deleted = :deleted")
    BigDecimal calculateAvgRating(@Param("shopId") Long shopId, @Param("status") Integer status, 
                                 @Param("deleted") Integer deleted);
    
    /**
     * 统计商铺的评价数量
     */
    @Query("SELECT COUNT(sr) FROM ShopReview sr WHERE sr.shopId = :shopId AND sr.status = :status " +
           "AND sr.deleted = :deleted")
    Long countReviews(@Param("shopId") Long shopId, @Param("status") Integer status, @Param("deleted") Integer deleted);
    
    /**
     * 统计各评分档次的数量
     */
    @Query("SELECT sr.rating, COUNT(sr) FROM ShopReview sr WHERE sr.shopId = :shopId AND sr.status = :status " +
           "AND sr.deleted = :deleted GROUP BY sr.rating ORDER BY sr.rating DESC")
    List<Object[]> countReviewsByRating(@Param("shopId") Long shopId, @Param("status") Integer status, 
                                      @Param("deleted") Integer deleted);
    
    /**
     * 查询最新的评价
     */
    @Query("SELECT sr FROM ShopReview sr WHERE sr.shopId = :shopId AND sr.status = :status " +
           "AND sr.deleted = :deleted ORDER BY sr.createdAt DESC")
    List<ShopReview> findLatestReviews(@Param("shopId") Long shopId, @Param("status") Integer status, 
                                     @Param("deleted") Integer deleted, Pageable pageable);
    
    /**
     * 查询高分评价（4分以上）
     */
    @Query("SELECT sr FROM ShopReview sr WHERE sr.shopId = :shopId AND sr.rating >= 4.0 AND sr.status = :status " +
           "AND sr.deleted = :deleted ORDER BY sr.rating DESC, sr.createdAt DESC")
    List<ShopReview> findHighRatingReviews(@Param("shopId") Long shopId, @Param("status") Integer status, 
                                         @Param("deleted") Integer deleted, Pageable pageable);
    
    /**
     * 查询有图片的评价
     */
    @Query("SELECT sr FROM ShopReview sr WHERE sr.shopId = :shopId AND sr.images IS NOT NULL " +
           "AND sr.images != '' AND sr.status = :status AND sr.deleted = :deleted " +
           "ORDER BY sr.createdAt DESC")
    List<ShopReview> findReviewsWithImages(@Param("shopId") Long shopId, @Param("status") Integer status, 
                                         @Param("deleted") Integer deleted, Pageable pageable);
    
    /**
     * 管理员查询：分页查询待审核的评价
     */
    Page<ShopReview> findByStatusAndDeletedOrderByCreatedAtDesc(Integer status, Integer deleted, Pageable pageable);
    
    /**
     * 管理员查询：根据状态查询评价
     */
    Page<ShopReview> findByStatusAndDeletedOrderByUpdatedAtDesc(Integer status, Integer deleted, Pageable pageable);
    
    /**
     * 根据用户ID查询评价
     */
    Page<ShopReview> findByUserIdAndDeletedOrderByCreatedAtDesc(Long userId, Integer deleted, Pageable pageable);
    
    /**
     * 更新评价点赞数
     */
    @Modifying
    @Query("UPDATE ShopReview sr SET sr.likes = sr.likes + :increment WHERE sr.id = :reviewId")
    void updateLikes(@Param("reviewId") Long reviewId, @Param("increment") Integer increment);
    
    /**
     * 批量更新商铺评价状态
     */
    @Modifying
    @Query("UPDATE ShopReview sr SET sr.status = :newStatus WHERE sr.shopId = :shopId AND sr.status = :oldStatus")
    void batchUpdateStatus(@Param("shopId") Long shopId, @Param("oldStatus") Integer oldStatus, 
                          @Param("newStatus") Integer newStatus);
    
    /**
     * 根据ID和删除标记查询评价
     */
    Optional<ShopReview> findByIdAndDeleted(Long id, Integer deleted);
    
    /**
     * 软删除商铺的所有评价
     */
    @Modifying
    @Query("UPDATE ShopReview sr SET sr.deleted = 1 WHERE sr.shopId = :shopId")
    void softDeleteByShopId(@Param("shopId") Long shopId);
    
    /**
     * 查询用户的评价历史
     */
    @Query("SELECT sr FROM ShopReview sr WHERE sr.userId = :userId AND sr.deleted = :deleted " +
           "ORDER BY sr.createdAt DESC")
    Page<ShopReview> findUserReviewHistory(@Param("userId") Long userId, @Param("deleted") Integer deleted, 
                                         Pageable pageable);
    
    /**
     * 统计用户的评价数量
     */
    Long countByUserIdAndDeleted(Long userId, Integer deleted);
}
