package com.hubu.cloud.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hubu.cloud.entity.Dish;
import com.hubu.cloud.service.DishService;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/dish")
public class DishController {

    private final DishService service;

    public DishController(DishService service) {
        this.service = service;
    }

    @Operation(summary = "创建菜品", description = "创建新的菜品信息")
    @PostMapping
    public Dish create(@RequestBody Dish dish) {
        return service.create(dish);
    }

    @Operation(summary = "更新菜品", description = "更新菜品信息")
    @PutMapping
    public Dish update(@RequestBody Dish dish) {
        return service.update(dish);
    }

    @Operation(summary = "删除菜品", description = "根据ID删除菜品")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @Operation(summary = "获取菜品详情", description = "根据ID获取菜品详细信息")
    @GetMapping("/{id}")
    public Dish getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @Operation(summary = "餐厅菜品列表", description = "根据餐厅ID获取菜品列表")
    @GetMapping("/byRestaurant/{restaurantId}")
    public List<Dish> listByRestaurant(@PathVariable Long restaurantId) {
        return service.listByRestaurant(restaurantId);
    }
}
