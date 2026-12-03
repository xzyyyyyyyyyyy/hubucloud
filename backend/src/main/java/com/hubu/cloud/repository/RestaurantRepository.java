package com.hubu.cloud.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.hubu.cloud.entity.Restaurant;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    
    // 根据分类查找商铺
    Page<Restaurant> findByCategory(String category, Pageable pageable);
    
    // 根据分类和状态查找商铺
    Page<Restaurant> findByCategoryAndStatus(String category, Integer status, Pageable pageable);
    
    // 根据状态查找商铺
    Page<Restaurant> findByStatus(Integer status, Pageable pageable);
    
    // 搜索商铺（名称或描述包含关键词）
    @Query("SELECT r FROM Restaurant r WHERE r.status = 1 AND " +
           "(r.name LIKE %:keyword% OR r.description LIKE %:keyword%)")
    Page<Restaurant> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
    
    // 根据分类和关键词搜索
    @Query("SELECT r FROM Restaurant r WHERE r.category = :category AND r.status = 1 AND " +
           "(r.name LIKE %:keyword% OR r.description LIKE %:keyword%)")
    Page<Restaurant> findByCategoryAndKeyword(@Param("category") String category, 
                                            @Param("keyword") String keyword, 
                                            Pageable pageable);
    
    // 根据价格范围查找商铺
    @Query("SELECT r FROM Restaurant r WHERE r.status = 1 AND " +
           "r.averagePrice BETWEEN :minPrice AND :maxPrice")
    Page<Restaurant> findByPriceRange(@Param("minPrice") BigDecimal minPrice, 
                                     @Param("maxPrice") BigDecimal maxPrice, 
                                     Pageable pageable);
    
    // 获取推荐商铺
    List<Restaurant> findByIsRecommendedTrueAndStatusOrderByRatingDesc(Integer status);
    
    // 根据评分查找商铺（排序）
    Page<Restaurant> findByStatusOrderByRatingDesc(Integer status, Pageable pageable);
    
    // 获取统计数据
    long countByStatus(Integer status);
    
    long countByCategory(String category);
    
    // 获取各分类的商铺数量
    @Query("SELECT r.category, COUNT(r) FROM Restaurant r WHERE r.status = 1 GROUP BY r.category")
    List<Object[]> countByCategories();
}
