package com.hubu.cloud.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hubu.cloud.entity.Restaurant;
import com.hubu.cloud.entity.RestaurantReview;
import com.hubu.cloud.entity.User;
import com.hubu.cloud.repository.RestaurantRepository;
import com.hubu.cloud.repository.RestaurantReviewRepository;
import com.hubu.cloud.repository.UserRepository;
import com.hubu.cloud.service.RestaurantService;

@Service
@Transactional
public class RestaurantServiceImpl implements RestaurantService {
    
    @Autowired
    private RestaurantRepository restaurantRepository;
    
    @Autowired
    private RestaurantReviewRepository reviewRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Override
    public Restaurant create(Restaurant restaurant) {
        return restaurantRepository.save(restaurant);
    }
    
    @Override
    public Restaurant update(Restaurant restaurant) {
        return restaurantRepository.save(restaurant);
    }
    
    @Override
    public void delete(Long id) {
        restaurantRepository.deleteById(id);
    }
    
    @Override
    public Restaurant getById(Long id) {
        return restaurantRepository.findById(id).orElse(null);
    }
    
    @Override
    public Page<Restaurant> list(Pageable pageable, String category, String keyword, 
                                BigDecimal minPrice, BigDecimal maxPrice, String sortBy) {
        // 根据不同条件查询
        if (keyword != null && !keyword.trim().isEmpty()) {
            if (category != null && !category.trim().isEmpty()) {
                return restaurantRepository.findByCategoryAndKeyword(category, keyword, pageable);
            } else {
                return restaurantRepository.searchByKeyword(keyword, pageable);
            }
        }
        
        if (category != null && !category.trim().isEmpty()) {
            return restaurantRepository.findByCategoryAndStatus(category, 1, pageable);
        }
        
        if (minPrice != null && maxPrice != null) {
            return restaurantRepository.findByPriceRange(minPrice, maxPrice, pageable);
        }
        
        return restaurantRepository.findByStatus(1, pageable);
    }
    
    @Override
    public Page<Restaurant> listByCategory(String category, Pageable pageable) {
        return restaurantRepository.findByCategoryAndStatus(category, 1, pageable);
    }
    
    @Override
    public Page<Restaurant> searchRestaurants(String keyword, Pageable pageable) {
        return restaurantRepository.searchByKeyword(keyword, pageable);
    }
    
    @Override
    public List<Restaurant> getRecommendedRestaurants(int limit) {
        return restaurantRepository.findByIsRecommendedTrueAndStatusOrderByRatingDesc(1);
    }
    
    @Override
    public RestaurantReview addReview(RestaurantReview review) {
        // 检查用户是否已经评论过
        boolean hasReviewed = reviewRepository.existsByRestaurantIdAndUserIdAndIsDeletedFalse(
            review.getRestaurantId(), review.getUserId());
        
        if (hasReviewed) {
            throw new RuntimeException("您已经评价过该商铺");
        }
        
        // 获取用户信息
        Optional<User> userOpt = userRepository.findById(review.getUserId());
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            // 使用nickname或realName作为显示名称
            String displayName = user.getNickname() != null ? user.getNickname() : user.getRealName();
            if (displayName == null) {
                displayName = user.getUsername();
            }
            review.setUserName(displayName);
            review.setUserAvatar(user.getAvatar());
        }
        
        RestaurantReview savedReview = reviewRepository.save(review);
        
        // 更新商铺统计数据
        updateRestaurantStats(review.getRestaurantId());
        
        return savedReview;
    }
    
    @Override
    public Page<RestaurantReview> getReviewsByRestaurant(Long restaurantId, Pageable pageable) {
        return reviewRepository.findByRestaurantIdAndIsDeletedFalseOrderByCreateTimeDesc(restaurantId, pageable);
    }
    
    @Override
    public void deleteReview(Long reviewId) {
        Optional<RestaurantReview> reviewOpt = reviewRepository.findById(reviewId);
        if (reviewOpt.isPresent()) {
            RestaurantReview review = reviewOpt.get();
            review.setIsDeleted(true);
            reviewRepository.save(review);
            
            // 更新商铺统计数据
            updateRestaurantStats(review.getRestaurantId());
        }
    }
    
    @Override
    public void updateRestaurantStats(Long restaurantId) {
        Optional<Restaurant> restaurantOpt = restaurantRepository.findById(restaurantId);
        if (restaurantOpt.isPresent()) {
            Restaurant restaurant = restaurantOpt.get();
            
            // 计算平均评分
            BigDecimal avgRating = reviewRepository.calculateAverageRating(restaurantId);
            if (avgRating != null) {
                restaurant.setRating(avgRating.setScale(1, RoundingMode.HALF_UP));
            }
            
            // 计算平均价格
            BigDecimal avgPrice = reviewRepository.calculateAveragePrice(restaurantId);
            if (avgPrice != null) {
                restaurant.setAveragePrice(avgPrice.setScale(2, RoundingMode.HALF_UP));
            }
            
            // 更新评论数量
            long reviewCount = reviewRepository.countByRestaurantIdAndIsDeletedFalse(restaurantId);
            restaurant.setReviewCount((int) reviewCount);
            
            restaurantRepository.save(restaurant);
        }
    }
    
    @Override
    public void toggleRecommended(Long restaurantId) {
        Optional<Restaurant> restaurantOpt = restaurantRepository.findById(restaurantId);
        if (restaurantOpt.isPresent()) {
            Restaurant restaurant = restaurantOpt.get();
            restaurant.setIsRecommended(!restaurant.getIsRecommended());
            restaurantRepository.save(restaurant);
        }
    }
    
    @Override
    public void updateStatus(Long restaurantId, Integer status) {
        Optional<Restaurant> restaurantOpt = restaurantRepository.findById(restaurantId);
        if (restaurantOpt.isPresent()) {
            Restaurant restaurant = restaurantOpt.get();
            restaurant.setStatus(status);
            restaurantRepository.save(restaurant);
        }
    }
    
    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        // 基本统计
        stats.put("total", restaurantRepository.count());
        stats.put("active", restaurantRepository.countByStatus(1));
        stats.put("inactive", restaurantRepository.countByStatus(0));
        stats.put("maintenance", restaurantRepository.countByStatus(2));
        
        // 分类统计
        List<Object[]> categoryStats = restaurantRepository.countByCategories();
        Map<String, Long> categories = new HashMap<>();
        for (Object[] stat : categoryStats) {
            categories.put((String) stat[0], (Long) stat[1]);
        }
        stats.put("categories", categories);
        
        return stats;
    }
    
    @Override
    public long getTotalReviews() {
        return reviewRepository.countByIsDeletedFalse();
    }
}
