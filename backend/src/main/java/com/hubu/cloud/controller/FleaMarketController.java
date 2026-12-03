package com.hubu.cloud.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hubu.cloud.entity.FleaItem;
import com.hubu.cloud.entity.FleaTrade;
import com.hubu.cloud.service.FleaMarketService;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/flea")
public class FleaMarketController {
    @Autowired
    private FleaMarketService service;

    @Operation(summary = "发布商品", description = "发布一条新的跳蚤市场商品")
    @PostMapping("/publish")
    public FleaItem publish(@RequestBody FleaItem item) {
        System.out.println("发布商品 - 收到的图片列表: " + item.getImages());
        System.out.println("发布商品 - 图片列表大小: " + (item.getImages() != null ? item.getImages().size() : "null"));
        if (item.getImages() != null) {
            for (int i = 0; i < item.getImages().size(); i++) {
                System.out.println("图片[" + i + "]: " + item.getImages().get(i));
            }
        }
        FleaItem savedItem = service.publish(item);
        System.out.println("保存后商品ID: " + savedItem.getId());
        System.out.println("保存后图片列表: " + savedItem.getImages());
        return savedItem;
    }

    @Operation(summary = "更新商品", description = "更新跳蚤市场商品信息")
    @PutMapping("/update")
    public FleaItem update(@RequestBody FleaItem item) {
        return service.update(item);
    }

    @Operation(summary = "删除商品", description = "根据ID删除跳蚤市场商品")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @Operation(summary = "获取商品详情", description = "根据ID获取跳蚤市场商品详细信息")
    @GetMapping("/{id}")
    public FleaItem getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @Operation(summary = "商品列表", description = "分页获取跳蚤市场商品列表")
    @GetMapping("/list")
    public Page<FleaItem> list(
            @RequestParam(defaultValue = "1") int current, 
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String condition,
            @RequestParam(required = false) String sortBy) {
        // current从1开始，需要转换为从0开始的page
        int page = Math.max(0, current - 1);
        Page<FleaItem> result = service.list(PageRequest.of(page, size), category, keyword, condition, sortBy);
        
        System.out.println("查询商品列表 - 总数: " + result.getTotalElements());
        System.out.println("查询商品列表 - 当前页商品数: " + result.getContent().size());
        
        for (FleaItem item : result.getContent()) {
            System.out.println("商品ID: " + item.getId() + ", 标题: " + item.getTitle());
            System.out.println("图片列表: " + item.getImages());
            System.out.println("图片数量: " + (item.getImages() != null ? item.getImages().size() : "null"));
        }
        
        return result;
    }

    @Operation(summary = "按状态查询商品", description = "根据状态获取商品列表")
    @GetMapping("/byStatus/{status}")
    public List<FleaItem> listByStatus(@PathVariable Integer status) {
        return service.listByStatus(status);
    }

    @Operation(summary = "按卖家查询商品", description = "根据卖家ID获取商品列表")
    @GetMapping("/bySeller/{sellerId}")
    public List<FleaItem> listBySeller(@PathVariable Long sellerId) {
        return service.listBySeller(sellerId);
    }

    @Operation(summary = "商品交易", description = "买家购买商品，创建交易记录")
    @PostMapping("/trade")
    public FleaTrade trade(@RequestParam Long itemId, @RequestParam Long buyerId) {
        return service.trade(itemId, buyerId);
    }

    @Operation(summary = "买家交易记录", description = "根据买家ID获取交易记录")
    @GetMapping("/trades/byBuyer/{buyerId}")
    public List<FleaTrade> listTradesByBuyer(@PathVariable Long buyerId) {
        return service.listTradesByBuyer(buyerId);
    }

    @Operation(summary = "卖家交易记录", description = "根据卖家ID获取交易记录")
    @GetMapping("/trades/bySeller/{sellerId}")
    public List<FleaTrade> listTradesBySeller(@PathVariable Long sellerId) {
        return service.listTradesBySeller(sellerId);
    }

    @Operation(summary = "商品交易记录", description = "根据商品ID获取交易记录")
    @GetMapping("/trades/byItem/{itemId}")
    public List<FleaTrade> listTradesByItem(@PathVariable Long itemId) {
        return service.listTradesByItem(itemId);
    }
}
