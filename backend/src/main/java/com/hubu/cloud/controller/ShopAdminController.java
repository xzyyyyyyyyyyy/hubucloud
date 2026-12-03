package com.hubu.cloud.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hubu.cloud.entity.Shop;
import com.hubu.cloud.service.ShopService;

/**
 * 商铺管理控制器
 */
@RestController
@RequestMapping("/admin/shops")
@CrossOrigin(origins = "*")
public class ShopAdminController {
    
    private final ShopService shopService;
    
    public ShopAdminController(ShopService shopService) {
        this.shopService = shopService;
    }
    
    /**
     * 管理员查询商铺（按状态）
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> adminGetShops(
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Shop> shops;
        
        if (category != null && !category.isEmpty()) {
            shops = shopService.adminGetShopsByCategory(category, status, pageable);
        } else if (status != null) {
            shops = shopService.adminGetShops(status, pageable);
        } else {
            shops = shopService.adminGetShops(null, pageable);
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
     * 管理员搜索商铺
     */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> adminSearchShops(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Shop> shops = shopService.adminSearchShops(keyword, pageable);
        
        Map<String, Object> response = new HashMap<>();
        response.put("shops", shops.getContent());
        response.put("total", shops.getTotalElements());
        response.put("page", page);
        response.put("size", size);
        response.put("totalPages", shops.getTotalPages());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 更新商铺状态
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<Shop> updateShopStatus(
            @PathVariable Long id,
            @RequestParam Integer status) {
        
        Shop shop = shopService.updateShopStatus(id, status);
        return ResponseEntity.ok(shop);
    }
    
    /**
     * 管理员获取商铺详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<Shop> getShopById(@PathVariable Long id) {
        Shop shop = shopService.getShopById(id);
        return ResponseEntity.ok(shop);
    }
    
    /**
     * 批量更新商铺状态
     */
    @PutMapping("/batch/status")
    public ResponseEntity<Map<String, String>> batchUpdateStatus(
            @RequestBody Map<String, Object> request) {
        
        @SuppressWarnings("unchecked")
        java.util.List<Long> ids = (java.util.List<Long>) request.get("ids");
        Integer status = (Integer) request.get("status");
        
        for (Long id : ids) {
            shopService.updateShopStatus(id, status);
        }
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "批量更新成功");
        return ResponseEntity.ok(response);
    }
}
