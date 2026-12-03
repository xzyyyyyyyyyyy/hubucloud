package com.hubu.cloud.service.impl;

import com.hubu.cloud.entity.Dish;
import com.hubu.cloud.repository.DishRepository;
import com.hubu.cloud.service.DishService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class DishServiceImpl implements DishService {
    @Autowired
    private DishRepository repository;

    @Override
    public Dish create(Dish dish) {
        dish.setCreateTime(LocalDateTime.now());
        dish.setStatus(1); // 默认上架
        return repository.save(dish);
    }

    @Override
    public Dish update(Dish dish) {
        return repository.save(dish);
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }

    @Override
    public Dish getById(Long id) {
        return repository.findById(id).orElse(null);
    }

    @Override
    public List<Dish> listByRestaurant(Long restaurantId) {
        return repository.findByRestaurantIdAndStatus(restaurantId, 1);
    }
}
