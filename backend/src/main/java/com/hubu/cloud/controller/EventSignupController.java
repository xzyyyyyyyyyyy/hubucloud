package com.hubu.cloud.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hubu.cloud.entity.EventSignup;
import com.hubu.cloud.service.EventSignupService;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/event/signup")
public class EventSignupController {
    @Autowired
    private EventSignupService service;

    @Operation(summary = "活动报名", description = "用户报名参加活动")
    @PostMapping
    public EventSignup signup(@RequestBody EventSignup signup) {
        return service.signup(signup);
    }

    @Operation(summary = "按活动查询报名", description = "根据活动ID获取所有报名记录")
    @GetMapping("/byEvent/{eventId}")
    public List<EventSignup> listByEvent(@PathVariable Long eventId) {
        return service.listByEvent(eventId);
    }

    @Operation(summary = "按用户查询报名", description = "根据用户ID获取所有活动报名记录")
    @GetMapping("/byUser/{userId}")
    public List<EventSignup> listByUser(@PathVariable Long userId) {
        return service.listByUser(userId);
    }

    @Operation(summary = "统计活动报名人数", description = "根据活动ID统计报名人数")
    @GetMapping("/count/{eventId}")
    public int countByEvent(@PathVariable Long eventId) {
        return service.countByEvent(eventId);
    }
}
