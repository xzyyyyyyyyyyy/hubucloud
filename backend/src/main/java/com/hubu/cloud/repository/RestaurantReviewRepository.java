package com.hubu.cloud.repository;

import java.math.BigDecimal;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.hubu.cloud.entity.RestaurantReview;

@Repository
public interface RestaurantReviewRepository extends JpaRepository<RestaurantReview, Long> {
    
    // 根据商铺ID获取评论（未删除的）
    Page<RestaurantReview> findByRestaurantIdAndIsDeletedFalseOrderByCreateTimeDesc(
        Long restaurantId, Pageable pageable);
    
    // 根据用户ID获取评论
    Page<RestaurantReview> findByUserIdAndIsDeletedFalseOrderByCreateTimeDesc(
        Long userId, Pageable pageable);
    
    // 计算商铺的平均评分
    @Query("SELECT AVG(r.rating) FROM RestaurantReview r WHERE r.restaurantId = :restaurantId AND r.isDeleted = false")
    BigDecimal calculateAverageRating(@Param("restaurantId") Long restaurantId);
    
    // 计算商铺的平均价格
    @Query("SELECT AVG(r.averagePrice) FROM RestaurantReview r WHERE r.restaurantId = :restaurantId AND r.isDeleted = false AND r.averagePrice IS NOT NULL")
    BigDecimal calculateAveragePrice(@Param("restaurantId") Long restaurantId);
    
    // 统计商铺评论数量
    long countByRestaurantIdAndIsDeletedFalse(Long restaurantId);
    
    // 检查用户是否已评论过某商铺
    boolean existsByRestaurantIdAndUserIdAndIsDeletedFalse(Long restaurantId, Long userId);
    
    // 获取所有评论总数（用于管理员统计）
    long countByIsDeletedFalse();
}
