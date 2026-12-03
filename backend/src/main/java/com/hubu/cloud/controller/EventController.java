package com.hubu.cloud.controller;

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

import com.hubu.cloud.entity.Event;
import com.hubu.cloud.service.EventService;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/event")
public class EventController {
    @Autowired
    private EventService service;

    @Operation(summary = "发布活动", description = "发布一条新的校园活动")
    @PostMapping("/publish")
    public Event publish(@RequestBody Event event) {
        return service.publish(event);
    }

    @Operation(summary = "活动列表", description = "分页获取校园活动列表")
    @GetMapping("/list")
    public Page<Event> list(@RequestParam int page, @RequestParam int size) {
        return service.list(PageRequest.of(page, size));
    }

    @Operation(summary = "获取活动详情", description = "根据ID获取活动详细信息")
    @GetMapping("/{id}")
    public Event getById(@PathVariable Long id) {
        return service.getById(id);
    }
}
