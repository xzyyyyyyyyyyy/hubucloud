package com.hubu.cloud.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.hubu.cloud.entity.Shop;
import com.hubu.cloud.entity.ShopImage;
import com.hubu.cloud.repository.ShopImageRepository;
import com.hubu.cloud.repository.ShopRepository;
import com.hubu.cloud.service.ShopService;
import com.hubu.cloud.service.UnifiedImageService;

/**
 * 商铺服务实现类
 */
@Service
@Transactional
public class ShopServiceImpl implements ShopService {
    
    @Autowired
    private ShopRepository shopRepository;
    
    @Autowired
    private ShopImageRepository shopImageRepository;
    
    @Autowired
    private UnifiedImageService unifiedImageService;
    
    // 常量定义
    private static final Integer STATUS_ACTIVE = 1;  // 上架
    private static final Integer STATUS_INACTIVE = 0;  // 下架
    private static final Integer NOT_DELETED = 0;
    private static final Integer DELETED = 1;
    
    @Override
    public Shop createShop(Shop shop) {
        // 设置默认值
        shop.setStatus(STATUS_INACTIVE);  // 默认下架，需要审核
        shop.setDeleted(NOT_DELETED);
        shop.setAvgRating(BigDecimal.valueOf(5.0));  // 默认5分
        shop.setTotalReviews(0);
        shop.setMonthlySales(0);
        shop.setSortOrder(0);
        shop.setCreatedAt(LocalDateTime.now());
        shop.setUpdatedAt(LocalDateTime.now());
        
        return shopRepository.save(shop);
    }
    
    @Override
    public Shop updateShop(Long id, Shop shop) {
        Shop existingShop = shopRepository.findByIdAndDeleted(id, NOT_DELETED)
                .orElseThrow(() -> new RuntimeException("商铺不存在: " + id));
        
        // 更新字段
        existingShop.setName(shop.getName());
        existingShop.setCategory(shop.getCategory());
        existingShop.setDescription(shop.getDescription());
        existingShop.setAddress(shop.getAddress());
        existingShop.setPhone(shop.getPhone());
        existingShop.setBusinessHours(shop.getBusinessHours());
        existingShop.setAvgPrice(shop.getAvgPrice());
        existingShop.setMinOrder(shop.getMinOrder());
        existingShop.setDeliveryFee(shop.getDeliveryFee());
        existingShop.setTags(shop.getTags());
        existingShop.setLatitude(shop.getLatitude());
        existingShop.setLongitude(shop.getLongitude());
        existingShop.setUpdatedAt(LocalDateTime.now());
        
        return shopRepository.save(existingShop);
    }
    
    @Override
    public void deleteShop(Long id) {
        Shop shop = shopRepository.findByIdAndDeleted(id, NOT_DELETED)
                .orElseThrow(() -> new RuntimeException("商铺不存在: " + id));
        shop.setDeleted(DELETED);
        shop.setUpdatedAt(LocalDateTime.now());
        shopRepository.save(shop);
        
        // 同时软删除所有相关图片
        shopImageRepository.softDeleteByShopId(id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Shop getShopById(Long id) {
        return shopRepository.findByIdAndDeleted(id, NOT_DELETED)
                .orElseThrow(() -> new RuntimeException("商铺不存在: " + id));
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Shop> getShopsByCategory(String category, Pageable pageable) {
        return shopRepository.findByCategoryAndStatusAndDeletedOrderBySortOrderDescCreatedAtDesc(
                category, STATUS_ACTIVE, NOT_DELETED, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Shop> getAllShops(Pageable pageable) {
        return shopRepository.findByStatusAndDeletedOrderBySortOrderDescCreatedAtDesc(
                STATUS_ACTIVE, NOT_DELETED, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Shop> searchShops(String keyword, Pageable pageable) {
        return shopRepository.searchShops(keyword, STATUS_ACTIVE, NOT_DELETED, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Shop> searchShopsByCategory(String category, String keyword, Pageable pageable) {
        return shopRepository.searchShopsByCategory(category, keyword, STATUS_ACTIVE, NOT_DELETED, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Shop> getShopsByPriceRange(String category, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        return shopRepository.findShopsByPriceRange(category, minPrice, maxPrice, STATUS_ACTIVE, NOT_DELETED, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Shop> getShopsByRating(String category, BigDecimal minRating, Pageable pageable) {
        return shopRepository.findShopsByRating(category, minRating, STATUS_ACTIVE, NOT_DELETED, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Shop> getHotShops(String category, Pageable pageable) {
        return shopRepository.findHotShops(category, STATUS_ACTIVE, NOT_DELETED, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Shop> getRecommendedShops(String category, Pageable pageable) {
        return shopRepository.findRecommendedShops(category, STATUS_ACTIVE, NOT_DELETED, pageable);
    }
    
    @Override
    public ShopImage uploadShopImage(Long shopId, String imageType, MultipartFile file, String title, String description) {
        // 验证商铺存在
        shopRepository.findByIdAndDeleted(shopId, NOT_DELETED)
                .orElseThrow(() -> new RuntimeException("商铺不存在: " + shopId));
        
        try {
            // 上传文件 - 使用统一图片服务
            String imageUrl = unifiedImageService.saveUploadedImage(file);
            
            // 获取当前类型图片的最大排序值
            Integer maxSortOrder = shopImageRepository.getMaxSortOrderByTypeAndShop(shopId, imageType, NOT_DELETED);
            if (maxSortOrder == null) {
                maxSortOrder = 0;
            }
            
            // 创建图片记录
            ShopImage shopImage = new ShopImage();
            shopImage.setShopId(shopId);
            shopImage.setImageType(imageType);
            shopImage.setImageUrl(imageUrl);
            shopImage.setTitle(title);
            shopImage.setDescription(description);
            shopImage.setSortOrder(maxSortOrder + 1);
            shopImage.setDeleted(NOT_DELETED);
            shopImage.setCreatedAt(LocalDateTime.now());
            shopImage.setUpdatedAt(LocalDateTime.now());
            
            return shopImageRepository.save(shopImage);
            
        } catch (Exception e) {
            throw new RuntimeException("图片上传失败: " + e.getMessage());
        }
    }
    
    @Override
    public void deleteShopImage(Long imageId) {
        ShopImage image = shopImageRepository.findByIdAndDeleted(imageId, NOT_DELETED)
                .orElseThrow(() -> new RuntimeException("图片不存在: " + imageId));
        
        // 软删除图片记录
        image.setDeleted(DELETED);
        image.setUpdatedAt(LocalDateTime.now());
        shopImageRepository.save(image);
        
        // 删除物理文件
        try {
            unifiedImageService.deleteImage(image.getImageUrl());
        } catch (Exception e) {
            // 文件删除失败不影响业务流程，记录日志即可
            System.err.println("删除文件失败: " + image.getImageUrl() + ", 错误: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ShopImage> getShopImages(Long shopId) {
        return shopImageRepository.findByShopIdAndDeletedOrderByImageTypeAscSortOrderAsc(shopId, NOT_DELETED);
    }
    
    @Override
    @Transactional(readOnly = true)
    public ShopImage getShopMainImage(Long shopId) {
        return shopImageRepository.findMainImage(shopId, NOT_DELETED).orElse(null);
    }
    
    @Override
    public void updateImageSort(Long imageId, Integer sortOrder) {
        shopImageRepository.updateSortOrder(imageId, sortOrder);
    }
    
    @Override
    public Shop updateShopStatus(Long id, Integer status) {
        Shop shop = shopRepository.findByIdAndDeleted(id, NOT_DELETED)
                .orElseThrow(() -> new RuntimeException("商铺不存在: " + id));
        shop.setStatus(status);
        shop.setUpdatedAt(LocalDateTime.now());
        
        return shopRepository.save(shop);
    }
    
    @Override
    public void updateShopRating(Long shopId, BigDecimal avgRating, Integer totalReviews) {
        shopRepository.updateShopRating(shopId, avgRating, totalReviews);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Object[]> getShopCountByCategory() {
        return shopRepository.countShopsByCategory(STATUS_ACTIVE, NOT_DELETED);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Shop> adminGetShops(Integer status, Pageable pageable) {
        return shopRepository.findByStatusAndDeletedOrderByUpdatedAtDesc(status, NOT_DELETED, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Shop> adminGetShopsByCategory(String category, Integer status, Pageable pageable) {
        return shopRepository.findByCategoryAndStatusAndDeletedOrderByUpdatedAtDesc(
                category, status, NOT_DELETED, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Shop> adminSearchShops(String keyword, Pageable pageable) {
        return shopRepository.adminSearchShops(keyword, NOT_DELETED, pageable);
    }
}
