package com.hubu.cloud.controller;

import com.hubu.cloud.entity.Shop;
import com.hubu.cloud.entity.ShopImage;
import com.hubu.cloud.service.ShopService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 商铺控制器
 */
@RestController
@RequestMapping("/shops")
@CrossOrigin(origins = "*")
public class ShopController {
    
    @Autowired
    private ShopService shopService;
    
    /**
     * 分页获取商铺列表（按分类）
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getShops(
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Shop> shops;
        
        if (category != null && !category.isEmpty()) {
            shops = shopService.getShopsByCategory(category, pageable);
        } else {
            shops = shopService.getAllShops(pageable);
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("shops", shops.getContent());
        response.put("total", shops.getTotalElements());
        response.put("page", page);
        response.put("size", size);
        response.put("totalPages", shops.getTotalPages());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 搜索商铺
     */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchShops(
            @RequestParam String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Shop> shops;
        
        if (category != null && !category.isEmpty()) {
            shops = shopService.searchShopsByCategory(category, keyword, pageable);
        } else {
            shops = shopService.searchShops(keyword, pageable);
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("shops", shops.getContent());
        response.put("total", shops.getTotalElements());
        response.put("page", page);
        response.put("size", size);
        response.put("totalPages", shops.getTotalPages());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 根据价格范围查询商铺
     */
    @GetMapping("/price-range")
    public ResponseEntity<Map<String, Object>> getShopsByPriceRange(
            @RequestParam String category,
            @RequestParam BigDecimal minPrice,
            @RequestParam BigDecimal maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Shop> shops = shopService.getShopsByPriceRange(category, minPrice, maxPrice, pageable);
        
        Map<String, Object> response = new HashMap<>();
        response.put("shops", shops.getContent());
        response.put("total", shops.getTotalElements());
        response.put("page", page);
        response.put("size", size);
        response.put("totalPages", shops.getTotalPages());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 根据评分查询商铺
     */
    @GetMapping("/rating")
    public ResponseEntity<Map<String, Object>> getShopsByRating(
            @RequestParam String category,
            @RequestParam BigDecimal minRating,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Shop> shops = shopService.getShopsByRating(category, minRating, pageable);
        
        Map<String, Object> response = new HashMap<>();
        response.put("shops", shops.getContent());
        response.put("total", shops.getTotalElements());
        response.put("page", page);
        response.put("size", size);
        response.put("totalPages", shops.getTotalPages());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 获取热门商铺
     */
    @GetMapping("/hot")
    public ResponseEntity<Map<String, Object>> getHotShops(
            @RequestParam String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Shop> shops = shopService.getHotShops(category, pageable);
        
        Map<String, Object> response = new HashMap<>();
        response.put("shops", shops.getContent());
        response.put("total", shops.getTotalElements());
        response.put("page", page);
        response.put("size", size);
        response.put("totalPages", shops.getTotalPages());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 获取推荐商铺
     */
    @GetMapping("/recommended")
    public ResponseEntity<Map<String, Object>> getRecommendedShops(
            @RequestParam String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Shop> shops = shopService.getRecommendedShops(category, pageable);
        
        Map<String, Object> response = new HashMap<>();
        response.put("shops", shops.getContent());
        response.put("total", shops.getTotalElements());
        response.put("page", page);
        response.put("size", size);
        response.put("totalPages", shops.getTotalPages());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 获取商铺详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<Shop> getShopById(@PathVariable Long id) {
        Shop shop = shopService.getShopById(id);
        return ResponseEntity.ok(shop);
    }
    
    /**
     * 创建商铺
     */
    @PostMapping
    public ResponseEntity<Shop> createShop(@RequestBody Shop shop) {
        Shop createdShop = shopService.createShop(shop);
        return ResponseEntity.ok(createdShop);
    }
    
    /**
     * 更新商铺
     */
    @PutMapping("/{id}")
    public ResponseEntity<Shop> updateShop(@PathVariable Long id, @RequestBody Shop shop) {
        Shop updatedShop = shopService.updateShop(id, shop);
        return ResponseEntity.ok(updatedShop);
    }
    
    /**
     * 删除商铺
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteShop(@PathVariable Long id) {
        shopService.deleteShop(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", "商铺删除成功");
        return ResponseEntity.ok(response);
    }
    
    /**
     * 上传商铺图片
     */
    @PostMapping("/{id}/images")
    public ResponseEntity<ShopImage> uploadShopImage(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            @RequestParam("imageType") String imageType,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String description) {
        
        ShopImage image = shopService.uploadShopImage(id, imageType, file, title, description);
        return ResponseEntity.ok(image);
    }
    
    /**
     * 获取商铺图片列表
     */
    @GetMapping("/{id}/images")
    public ResponseEntity<List<ShopImage>> getShopImages(@PathVariable Long id) {
        List<ShopImage> images = shopService.getShopImages(id);
        return ResponseEntity.ok(images);
    }
    
    /**
     * 删除商铺图片
     */
    @DeleteMapping("/images/{imageId}")
    public ResponseEntity<Map<String, String>> deleteShopImage(@PathVariable Long imageId) {
        shopService.deleteShopImage(imageId);
        Map<String, String> response = new HashMap<>();
        response.put("message", "图片删除成功");
        return ResponseEntity.ok(response);
    }
    
    /**
     * 更新图片排序
     */
    @PutMapping("/images/{imageId}/sort")
    public ResponseEntity<Map<String, String>> updateImageSort(
            @PathVariable Long imageId,
            @RequestParam Integer sortOrder) {
        
        shopService.updateImageSort(imageId, sortOrder);
        Map<String, String> response = new HashMap<>();
        response.put("message", "排序更新成功");
        return ResponseEntity.ok(response);
    }
    
    /**
     * 获取分类统计
     */
    @GetMapping("/stats/categories")
    public ResponseEntity<List<Object[]>> getCategoryStats() {
        List<Object[]> stats = shopService.getShopCountByCategory();
        return ResponseEntity.ok(stats);
    }
}
