package com.hubu.cloud.service;

import com.hubu.cloud.entity.Dish;
import java.util.List;

public interface DishService {
    Dish create(Dish dish);
    Dish update(Dish dish);
    void delete(Long id);
    Dish getById(Long id);
    List<Dish> listByRestaurant(Long restaurantId);
}
