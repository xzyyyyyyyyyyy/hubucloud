package com.hubu.cloud.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.hubu.cloud.entity.ShopReview;

/**
 * 商铺评价服务接口
 */
public interface ShopReviewService {
    
    /**
     * 创建评价
     */
    ShopReview createReview(ShopReview review);
    
    /**
     * 更新评价
     */
    ShopReview updateReview(Long id, ShopReview review);
    
    /**
     * 删除评价
     */
    void deleteReview(Long id);
    
    /**
     * 根据ID获取评价
     */
    ShopReview getReviewById(Long id);
    
    /**
     * 分页获取商铺评价
     */
    Page<ShopReview> getShopReviews(Long shopId, Pageable pageable);
    
    /**
     * 获取用户对商铺的评价
     */
    ShopReview getUserShopReview(Long shopId, Long userId);
    
    /**
     * 检查用户是否已评价
     */
    boolean hasUserReviewed(Long shopId, Long userId);
    
    /**
     * 获取商铺评分统计
     */
    Object[] getShopRatingStats(Long shopId);
    
    /**
     * 获取商铺最新评价
     */
    List<ShopReview> getLatestReviews(Long shopId, int limit);
    
    /**
     * 获取商铺高分评价
     */
    List<ShopReview> getHighRatingReviews(Long shopId, int limit);
    
    /**
     * 获取带图片的评价
     */
    List<ShopReview> getReviewsWithImages(Long shopId, int limit);
    
    /**
     * 更新评价点赞数
     */
    void updateReviewLikes(Long reviewId, Integer increment);
    
    /**
     * 更新评价状态
     */
    ShopReview updateReviewStatus(Long id, Integer status);
    
    /**
     * 管理员获取待审核评价
     */
    Page<ShopReview> getPendingReviews(Pageable pageable);
    
    /**
     * 管理员根据状态获取评价
     */
    Page<ShopReview> getReviewsByStatus(Integer status, Pageable pageable);
    
    /**
     * 获取用户评价历史
     */
    Page<ShopReview> getUserReviewHistory(Long userId, Pageable pageable);
}
