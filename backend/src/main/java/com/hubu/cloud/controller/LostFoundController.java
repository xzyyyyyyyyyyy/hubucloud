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

import com.hubu.cloud.entity.LostFound;
import com.hubu.cloud.service.LostFoundService;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/lostfound")
public class LostFoundController {
    private final LostFoundService service;

    @Autowired
    public LostFoundController(LostFoundService service) {
        this.service = service;
    }

    @Operation(summary = "发布失物招领信息", description = "发布一条新的失物招领信息")
    @PostMapping("/publish")
    public LostFound publish(@RequestBody LostFound lostFound) {
        return service.publish(lostFound);
    }

    @Operation(summary = "分页查询失物招领", description = "分页获取所有失物招领信息")
    @GetMapping("/list")
    public PageResponse<LostFound> list(@RequestParam int current, @RequestParam int size,
                                        @RequestParam(required = false) Integer type,
                                        @RequestParam(required = false) String category,
                                        @RequestParam(required = false) String keyword) {
        PageRequest pageRequest = PageRequest.of(current - 1, size);
        Page<LostFound> page;
        if (type != null) {
            page = service.listByType(type, pageRequest);
        } else if (category != null) {
            page = service.listByCategory(category, pageRequest);
        } else {
            page = service.list(pageRequest);
        }
        PageResponse<LostFound> resp = new PageResponse<>();
        resp.setRecords(page.getContent());
        resp.setTotal(page.getTotalElements());
        resp.setCurrent(current);
        resp.setSize(size);
        resp.setPages(page.getTotalPages());
        return resp;
    }

    @Operation(summary = "按分类查询失物招领", description = "根据物品分类获取失物招领信息列表")
    @GetMapping("/byCategory/{category}")
    public List<LostFound> listByCategory(@PathVariable String category) {
        return service.listByCategory(category);
    }

    @Operation(summary = "按类型查询失物招领", description = "根据类型（寻物/招领）获取信息列表")
    @GetMapping("/byType/{type}")
    public List<LostFound> listByType(@PathVariable Integer type) {
        return service.listByType(type);
    }

    @Operation(summary = "按状态查询失物招领", description = "根据状态获取失物招领信息列表")
    @GetMapping("/byStatus/{status}")
    public List<LostFound> listByStatus(@PathVariable Integer status) {
        return service.listByStatus(status);
    }

    @Operation(summary = "获取失物招领详情", description = "根据ID获取失物招领详细信息")
    @GetMapping("/{id}")
    public LostFound getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @Operation(summary = "认领失物", description = "根据ID认领失物")
    @PostMapping("/claim/{id}")
    public LostFound claim(@PathVariable Long id) {
        return service.claim(id);
    }

    @Operation(summary = "标记为已归还", description = "根据ID标记失物为已归还状态")
    @PostMapping("/return/{id}")
    public LostFound markAsReturned(@PathVariable Long id) {
        return service.markAsReturned(id);
    }

    @Operation(summary = "关闭失物招领", description = "根据ID关闭失物招领")
    @PostMapping("/close/{id}")
    public LostFound close(@PathVariable Long id) {
        return service.close(id);
    }

    @Operation(summary = "更新失物招领信息", description = "根据ID更新失物招领信息")
    @PutMapping("/update/{id}")
    public LostFound update(@PathVariable Long id, @RequestBody LostFound lostFound) {
        lostFound.setId(id);
        return service.update(lostFound);
    }

    @Operation(summary = "删除失物招领信息", description = "根据ID删除失物招领信息")
    @DeleteMapping("/delete/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @Operation(summary = "获取最新失物招领", description = "获取最新的失物招领信息")
    @GetMapping("/latest")
    public List<LostFound> getLatest(@RequestParam(defaultValue = "8") int limit) {
        return service.getLatest(limit);
    }

    @Operation(summary = "获取紧急失物招领", description = "获取标记为紧急的失物招领信息")
    @GetMapping("/urgent")
    public List<LostFound> getUrgent(@RequestParam(defaultValue = "5") int limit) {
        return service.getUrgent(limit);
    }
}
