package com.hubu.cloud.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.hubu.cloud.entity.ShopImage;

/**
 * 商铺图片Repository
 */
@Repository
public interface ShopImageRepository extends JpaRepository<ShopImage, Long> {
    
    /**
     * 根据商铺ID查询所有图片，按类型和排序值排序
     */
    List<ShopImage> findByShopIdAndDeletedOrderByImageTypeAscSortOrderAsc(Long shopId, Integer deleted);
    
    /**
     * 根据商铺ID和图片类型查询图片
     */
    List<ShopImage> findByShopIdAndImageTypeAndDeletedOrderBySortOrderAsc(
            Long shopId, String imageType, Integer deleted);
    
    /**
     * 查询商铺的主图（第一张main类型图片）
     */
    @Query("SELECT si FROM ShopImage si WHERE si.shopId = :shopId AND si.imageType = 'main' " +
           "AND si.deleted = :deleted ORDER BY si.sortOrder ASC")
    Optional<ShopImage> findMainImage(@Param("shopId") Long shopId, @Param("deleted") Integer deleted);
    
    /**
     * 根据商铺ID删除所有图片（软删除）
     */
    @Modifying
    @Query("UPDATE ShopImage si SET si.deleted = 1 WHERE si.shopId = :shopId")
    void softDeleteByShopId(@Param("shopId") Long shopId);
    
    /**
     * 根据图片URL查询图片
     */
    Optional<ShopImage> findByImageUrlAndDeleted(String imageUrl, Integer deleted);
    
    /**
     * 统计商铺的图片数量
     */
    @Query("SELECT COUNT(si) FROM ShopImage si WHERE si.shopId = :shopId AND si.deleted = :deleted")
    Long countByShopIdAndDeleted(@Param("shopId") Long shopId, @Param("deleted") Integer deleted);
    
    /**
     * 统计某类型图片数量
     */
    @Query("SELECT COUNT(si) FROM ShopImage si WHERE si.shopId = :shopId AND si.imageType = :imageType " +
           "AND si.deleted = :deleted")
    Long countByShopIdAndImageTypeAndDeleted(@Param("shopId") Long shopId, @Param("imageType") String imageType, 
                                           @Param("deleted") Integer deleted);
    
    /**
     * 获取某类型图片的最大排序值
     */
    @Query("SELECT COALESCE(MAX(si.sortOrder), 0) FROM ShopImage si WHERE si.shopId = :shopId " +
           "AND si.imageType = :imageType AND si.deleted = :deleted")
    Integer getMaxSortOrderByTypeAndShop(@Param("shopId") Long shopId, @Param("imageType") String imageType, 
                                       @Param("deleted") Integer deleted);
    
    /**
     * 批量更新图片排序
     */
    @Modifying
    @Query("UPDATE ShopImage si SET si.sortOrder = :sortOrder WHERE si.id = :imageId")
    void updateSortOrder(@Param("imageId") Long imageId, @Param("sortOrder") Integer sortOrder);
    
    /**
     * 根据ID和删除标记查询图片
     */
    Optional<ShopImage> findByIdAndDeleted(Long id, Integer deleted);
    
    /**
     * 查询所有已删除的图片（用于清理）
     */
    @Query("SELECT si FROM ShopImage si WHERE si.deleted = 1")
    List<ShopImage> findDeletedImages();
    
    /**
     * 物理删除图片记录
     */
    @Modifying
    @Query("DELETE FROM ShopImage si WHERE si.id = :imageId")
    void physicalDelete(@Param("imageId") Long imageId);
}
