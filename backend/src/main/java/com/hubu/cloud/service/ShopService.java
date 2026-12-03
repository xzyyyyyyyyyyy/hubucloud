package com.hubu.cloud.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import com.hubu.cloud.entity.Shop;
import com.hubu.cloud.entity.ShopImage;

/**
 * 商铺服务接口
 */
public interface ShopService {
    
    /**
     * 创建商铺
     */
    Shop createShop(Shop shop);
    
    /**
     * 更新商铺信息
     */
    Shop updateShop(Long id, Shop shop);
    
    /**
     * 删除商铺（软删除）
     */
    void deleteShop(Long id);
    
    /**
     * 根据ID查询商铺详情
     */
    Shop getShopById(Long id);
    
    /**
     * 分页查询商铺（按分类）
     */
    Page<Shop> getShopsByCategory(String category, Pageable pageable);
    
    /**
     * 分页查询所有商铺
     */
    Page<Shop> getAllShops(Pageable pageable);
    
    /**
     * 搜索商铺
     */
    Page<Shop> searchShops(String keyword, Pageable pageable);
    
    /**
     * 根据分类搜索商铺
     */
    Page<Shop> searchShopsByCategory(String category, String keyword, Pageable pageable);
    
    /**
     * 根据价格范围查询商铺
     */
    Page<Shop> getShopsByPriceRange(String category, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);
    
    /**
     * 根据评分查询商铺
     */
    Page<Shop> getShopsByRating(String category, BigDecimal minRating, Pageable pageable);
    
    /**
     * 获取热门商铺
     */
    Page<Shop> getHotShops(String category, Pageable pageable);
    
    /**
     * 获取推荐商铺
     */
    Page<Shop> getRecommendedShops(String category, Pageable pageable);
    
    /**
     * 上传商铺图片
     */
    ShopImage uploadShopImage(Long shopId, String imageType, MultipartFile file, String title, String description);
    
    /**
     * 删除商铺图片
     */
    void deleteShopImage(Long imageId);
    
    /**
     * 获取商铺图片列表
     */
    List<ShopImage> getShopImages(Long shopId);
    
    /**
     * 获取商铺主图
     */
    ShopImage getShopMainImage(Long shopId);
    
    /**
     * 更新图片排序
     */
    void updateImageSort(Long imageId, Integer sortOrder);
    
    /**
     * 更新商铺状态
     */
    Shop updateShopStatus(Long id, Integer status);
    
    /**
     * 更新商铺评分统计
     */
    void updateShopRating(Long shopId, BigDecimal avgRating, Integer totalReviews);
    
    /**
     * 统计分类商铺数量
     */
    List<Object[]> getShopCountByCategory();
    
    /**
     * 管理员查询商铺
     */
    Page<Shop> adminGetShops(Integer status, Pageable pageable);
    
    /**
     * 管理员根据分类查询商铺
     */
    Page<Shop> adminGetShopsByCategory(String category, Integer status, Pageable pageable);
    
    /**
     * 管理员搜索商铺
     */
    Page<Shop> adminSearchShops(String keyword, Pageable pageable);
}
