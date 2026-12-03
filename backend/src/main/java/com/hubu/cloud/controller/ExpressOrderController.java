package com.hubu.cloud.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hubu.cloud.common.Result;
import com.hubu.cloud.entity.ExpressOrder;
import com.hubu.cloud.service.ExpressOrderService;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/express")
public class ExpressOrderController {
    @Autowired
    private ExpressOrderService service;

    @Operation(summary = "发布快递代拿订单", description = "发布一条新的快递代拿订单")
    @PostMapping("/publish")
    public Result<ExpressOrder> publish(@RequestBody ExpressOrder order) {
        ExpressOrder result = service.publish(order);
        return Result.success("发布成功", result);
    }

    @Operation(summary = "接单", description = "快递员接单")
    @PostMapping("/take")
    public Result<ExpressOrder> takeOrder(@RequestParam Long orderId, @RequestParam Long takerId) {
        ExpressOrder result = service.takeOrder(orderId, takerId);
        return Result.success("接单成功", result);
    }

    @Operation(summary = "完成订单", description = "快递员完成订单")
    @PostMapping("/finish")
    public Result<ExpressOrder> finishOrder(@RequestParam Long orderId) {
        ExpressOrder result = service.finishOrder(orderId);
        return Result.success("订单完成", result);
    }

    @Operation(summary = "取消订单", description = "快递员取消订单")
    @PostMapping("/cancel")
    public Result<ExpressOrder> cancelOrder(@RequestParam Long orderId) {
        ExpressOrder result = service.cancelOrder(orderId);
        return Result.success("订单已取消", result);
    }

    @Operation(summary = "订单列表", description = "分页获取快递代拿订单列表")
    @GetMapping("/list")
    public Result<Page<ExpressOrder>> list(
            @RequestParam(name = "current", defaultValue = "1") int current,
            @RequestParam(name = "size", defaultValue = "10") int size
    ) {
        Page<ExpressOrder> result = service.list(PageRequest.of(current - 1, size));
        return Result.success("获取订单列表成功", result);
    }

    @Operation(summary = "按状态查询订单", description = "根据状态获取快递订单列表")
    @GetMapping("/byStatus/{status}")
    public Result<List<ExpressOrder>> listByStatus(@PathVariable Integer status) {
        List<ExpressOrder> result = service.listByStatus(status);
        return Result.success("查询成功", result);
    }

    @Operation(summary = "按发布者查询订单", description = "根据发布者ID获取订单列表")
    @GetMapping("/byPublisher/{publisherId}")
    public Result<List<ExpressOrder>> listByPublisher(@PathVariable Long publisherId) {
        List<ExpressOrder> result = service.listByPublisher(publisherId);
        return Result.success("查询成功", result);
    }

    @Operation(summary = "按接单人查询订单", description = "根据接单人ID获取订单列表")
    @GetMapping("/byTaker/{takerId}")
    public Result<List<ExpressOrder>> listByTaker(@PathVariable Long takerId) {
        List<ExpressOrder> result = service.listByTaker(takerId);
        return Result.success("查询成功", result);
    }

    @Operation(summary = "获取订单详情", description = "根据ID获取快递订单详细信息")
    @GetMapping("/{id}")
    public Result<ExpressOrder> getById(@PathVariable Long id) {
        ExpressOrder result = service.getById(id);
        return Result.success("获取详情成功", result);
    }
}
