package com.hubu.cloud.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.hubu.cloud.entity.Shop;

/**
 * 商铺Repository
 */
@Repository
public interface ShopRepository extends JpaRepository<Shop, Long> {
    
    /**
     * 根据分类查询上架的商铺
     */
    Page<Shop> findByCategoryAndStatusAndDeletedOrderBySortOrderDescCreatedAtDesc(
            String category, Integer status, Integer deleted, Pageable pageable);
    
    /**
     * 查询所有上架的商铺
     */
    Page<Shop> findByStatusAndDeletedOrderBySortOrderDescCreatedAtDesc(
            Integer status, Integer deleted, Pageable pageable);
    
    /**
     * 根据关键词搜索商铺
     */
    @Query("SELECT s FROM Shop s WHERE (s.name LIKE %:keyword% OR s.description LIKE %:keyword% OR s.tags LIKE %:keyword%) " +
           "AND s.status = :status AND s.deleted = :deleted ORDER BY s.sortOrder DESC, s.createdAt DESC")
    Page<Shop> searchShops(@Param("keyword") String keyword, @Param("status") Integer status, 
                          @Param("deleted") Integer deleted, Pageable pageable);
    
    /**
     * 根据分类和关键词搜索商铺
     */
    @Query("SELECT s FROM Shop s WHERE s.category = :category AND " +
           "(s.name LIKE %:keyword% OR s.description LIKE %:keyword% OR s.tags LIKE %:keyword%) " +
           "AND s.status = :status AND s.deleted = :deleted ORDER BY s.sortOrder DESC, s.createdAt DESC")
    Page<Shop> searchShopsByCategory(@Param("category") String category, @Param("keyword") String keyword, 
                                   @Param("status") Integer status, @Param("deleted") Integer deleted, Pageable pageable);
    
    /**
     * 根据价格范围查询商铺
     */
    @Query("SELECT s FROM Shop s WHERE s.category = :category AND s.avgPrice BETWEEN :minPrice AND :maxPrice " +
           "AND s.status = :status AND s.deleted = :deleted ORDER BY s.sortOrder DESC, s.createdAt DESC")
    Page<Shop> findShopsByPriceRange(@Param("category") String category, @Param("minPrice") BigDecimal minPrice, 
                                    @Param("maxPrice") BigDecimal maxPrice, @Param("status") Integer status, 
                                    @Param("deleted") Integer deleted, Pageable pageable);
    
    /**
     * 根据评分范围查询商铺
     */
    @Query("SELECT s FROM Shop s WHERE s.category = :category AND s.avgRating >= :minRating " +
           "AND s.status = :status AND s.deleted = :deleted ORDER BY s.avgRating DESC, s.sortOrder DESC")
    Page<Shop> findShopsByRating(@Param("category") String category, @Param("minRating") BigDecimal minRating, 
                                @Param("status") Integer status, @Param("deleted") Integer deleted, Pageable pageable);
    
    /**
     * 获取热门商铺（按月销量排序）
     */
    @Query("SELECT s FROM Shop s WHERE s.category = :category AND s.status = :status AND s.deleted = :deleted " +
           "ORDER BY s.monthlySales DESC, s.avgRating DESC, s.sortOrder DESC")
    Page<Shop> findHotShops(@Param("category") String category, @Param("status") Integer status, 
                           @Param("deleted") Integer deleted, Pageable pageable);
    
    /**
     * 获取推荐商铺（按评分排序）
     */
    @Query("SELECT s FROM Shop s WHERE s.category = :category AND s.avgRating >= 4.0 AND s.status = :status " +
           "AND s.deleted = :deleted ORDER BY s.avgRating DESC, s.totalReviews DESC, s.sortOrder DESC")
    Page<Shop> findRecommendedShops(@Param("category") String category, @Param("status") Integer status, 
                                  @Param("deleted") Integer deleted, Pageable pageable);
    
    /**
     * 根据ID和删除标记查询商铺
     */
    Optional<Shop> findByIdAndDeleted(Long id, Integer deleted);
    
    /**
     * 统计各分类的商铺数量
     */
    @Query("SELECT s.category, COUNT(s) FROM Shop s WHERE s.status = :status AND s.deleted = :deleted GROUP BY s.category")
    List<Object[]> countShopsByCategory(@Param("status") Integer status, @Param("deleted") Integer deleted);
    
    /**
     * 管理员查询：根据状态分页查询商铺
     */
    Page<Shop> findByStatusAndDeletedOrderByUpdatedAtDesc(Integer status, Integer deleted, Pageable pageable);
    
    /**
     * 管理员查询：根据分类和状态查询商铺
     */
    Page<Shop> findByCategoryAndStatusAndDeletedOrderByUpdatedAtDesc(
            String category, Integer status, Integer deleted, Pageable pageable);
    
    /**
     * 管理员搜索：根据关键词搜索所有状态的商铺
     */
    @Query("SELECT s FROM Shop s WHERE (s.name LIKE %:keyword% OR s.description LIKE %:keyword% OR s.address LIKE %:keyword%) " +
           "AND s.deleted = :deleted ORDER BY s.updatedAt DESC")
    Page<Shop> adminSearchShops(@Param("keyword") String keyword, @Param("deleted") Integer deleted, Pageable pageable);
    
    /**
     * 更新商铺评分
     */
    @Query("UPDATE Shop s SET s.avgRating = :avgRating, s.totalReviews = :totalReviews WHERE s.id = :shopId")
    void updateShopRating(@Param("shopId") Long shopId, @Param("avgRating") BigDecimal avgRating, 
                         @Param("totalReviews") Integer totalReviews);
}
