package com.hubu.cloud.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.hubu.cloud.entity.Restaurant;
import com.hubu.cloud.entity.RestaurantReview;

public interface RestaurantService {
    
    // 基本CRUD操作
    Restaurant create(Restaurant restaurant);
    Restaurant update(Restaurant restaurant);
    void delete(Long id);
    Restaurant getById(Long id);
    
    // 分页查询
    Page<Restaurant> list(Pageable pageable, String category, String keyword, 
                         BigDecimal minPrice, BigDecimal maxPrice, String sortBy);
    
    // 根据分类获取商铺列表
    Page<Restaurant> listByCategory(String category, Pageable pageable);
    
    // 搜索商铺
    Page<Restaurant> searchRestaurants(String keyword, Pageable pageable);
    
    // 获取推荐商铺
    List<Restaurant> getRecommendedRestaurants(int limit);
    
    // 评论相关
    RestaurantReview addReview(RestaurantReview review);
    Page<RestaurantReview> getReviewsByRestaurant(Long restaurantId, Pageable pageable);
    void deleteReview(Long reviewId);
    
    // 更新商铺的评分和人均价格
    void updateRestaurantStats(Long restaurantId);
    
    // 管理员功能
    void toggleRecommended(Long restaurantId);
    void updateStatus(Long restaurantId, Integer status);
    
    // 统计数据
    Map<String, Object> getStatistics();
    long getTotalReviews();
}
