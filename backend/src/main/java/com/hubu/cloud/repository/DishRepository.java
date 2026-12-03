package com.hubu.cloud.repository;

import com.hubu.cloud.entity.Dish;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DishRepository extends JpaRepository<Dish, Long> {
    List<Dish> findByRestaurantIdAndStatus(Long restaurantId, Integer status);
}
