package com.hubu.cloud.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hubu.cloud.entity.Restaurant;
import com.hubu.cloud.entity.RestaurantReview;
import com.hubu.cloud.service.RestaurantService;

@RestController
@RequestMapping("/restaurant")
public class RestaurantController {
    
    @Autowired
    private RestaurantService restaurantService;
    
    // 创建商铺
    @PostMapping
    public ResponseEntity<Restaurant> create(@RequestBody Restaurant restaurant) {
        Restaurant saved = restaurantService.create(restaurant);
        return ResponseEntity.ok(saved);
    }
    
    // 更新商铺
    @PutMapping
    public ResponseEntity<Restaurant> update(@RequestBody Restaurant restaurant) {
        Restaurant updated = restaurantService.update(restaurant);
        return ResponseEntity.ok(updated);
    }
    
    // 删除商铺
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        restaurantService.delete(id);
        return ResponseEntity.ok().build();
    }
    
    // 获取商铺详情
    @GetMapping("/{id}")
    public ResponseEntity<Restaurant> getById(@PathVariable Long id) {
        Restaurant restaurant = restaurantService.getById(id);
        return ResponseEntity.ok(restaurant);
    }
    
    // 分页获取商铺列表
    @GetMapping("/list")
    public ResponseEntity<Page<Restaurant>> list(
            @RequestParam(defaultValue = "0") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "rating") String sortBy) {
        
        Sort sort = Sort.by(Sort.Direction.DESC, getSortField(sortBy));
        Pageable pageable = PageRequest.of(current, size, sort);
        
        Page<Restaurant> result = restaurantService.list(pageable, category, keyword, minPrice, maxPrice, sortBy);
        return ResponseEntity.ok(result);
    }
    
    // 根据分类获取商铺
    @GetMapping("/category/{category}")
    public ResponseEntity<Page<Restaurant>> listByCategory(
            @PathVariable String category,
            @RequestParam(defaultValue = "0") int current,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(current, size, Sort.by(Sort.Direction.DESC, "rating"));
        Page<Restaurant> result = restaurantService.listByCategory(category, pageable);
        return ResponseEntity.ok(result);
    }
    
    // 搜索商铺
    @GetMapping("/search")
    public ResponseEntity<Page<Restaurant>> search(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int current,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(current, size);
        Page<Restaurant> result = restaurantService.searchRestaurants(keyword, pageable);
        return ResponseEntity.ok(result);
    }
    
    // 获取推荐商铺
    @GetMapping("/recommend")
    public ResponseEntity<List<Restaurant>> getRecommended(
            @RequestParam(defaultValue = "6") int limit) {
        List<Restaurant> result = restaurantService.getRecommendedRestaurants(limit);
        return ResponseEntity.ok(result);
    }
    
    // 添加评论
    @PostMapping("/review")
    public ResponseEntity<RestaurantReview> addReview(@RequestBody RestaurantReview review) {
        RestaurantReview saved = restaurantService.addReview(review);
        return ResponseEntity.ok(saved);
    }
    
    // 获取商铺评论
    @GetMapping("/{id}/reviews")
    public ResponseEntity<Page<RestaurantReview>> getReviews(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int current,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(current, size);
        Page<RestaurantReview> result = restaurantService.getReviewsByRestaurant(id, pageable);
        return ResponseEntity.ok(result);
    }
    
    // 删除评论（管理员）
    @DeleteMapping("/review/{reviewId}")
    public ResponseEntity<Void> deleteReview(@PathVariable Long reviewId) {
        restaurantService.deleteReview(reviewId);
        return ResponseEntity.ok().build();
    }
    
    // 切换推荐状态（管理员）
    @PostMapping("/{id}/toggle-recommend")
    public ResponseEntity<Void> toggleRecommended(@PathVariable Long id) {
        restaurantService.toggleRecommended(id);
        return ResponseEntity.ok().build();
    }
    
    // 更新商铺状态（管理员）
    @PostMapping("/{id}/status")
    public ResponseEntity<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        restaurantService.updateStatus(id, status);
        return ResponseEntity.ok().build();
    }
    
    // 获取统计数据（管理员）
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getStatistics() {
        Map<String, Object> stats = restaurantService.getStatistics();
        stats.put("totalReviews", restaurantService.getTotalReviews());
        return ResponseEntity.ok(stats);
    }
    
    // 辅助方法：获取排序字段
    private String getSortField(String sortBy) {
        switch (sortBy) {
            case "price_asc":
                return "averagePrice";
            case "price_desc":
                return "averagePrice";
            case "rating_desc":
            default:
                return "rating";
        }
    }
}
