package com.hubu.cloud.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hubu.cloud.entity.Post;
import com.hubu.cloud.service.PostService;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/post")
public class PostController {
    private final PostService service;

    @Autowired
    public PostController(PostService service) {
        this.service = service;
    }

    @Operation(summary = "发布帖子", description = "发布一条新的论坛帖子")
    @PostMapping("/publish")
    public Post publish(@RequestBody Post post) {
        return service.publish(post);
    }

    @Operation(summary = "删除帖子", description = "根据ID删除帖子")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @Operation(summary = "获取帖子详情", description = "根据ID获取帖子详细信息")
    @GetMapping("/{id}")
    public Post getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @Operation(summary = "帖子列表", description = "分页获取帖子列表")
    @GetMapping("/list")
    public Page<Post> list(@RequestParam int page, @RequestParam int size) {
        return service.list(PageRequest.of(page, size));
    }

    @Operation(summary = "用户发帖列表", description = "根据用户ID获取其所有帖子")
    @GetMapping("/byUser/{userId}")
    public List<Post> listByUser(@PathVariable Long userId) {
        return service.listByUser(userId);
    }

    @Operation(summary = "点赞帖子", description = "用户点赞帖子")
    @PostMapping("/like")
    public void like(@RequestParam Long postId, @RequestParam Long userId) {
        service.like(postId, userId);
    }

    @Operation(summary = "取消点赞帖子", description = "用户取消点赞帖子")
    @PostMapping("/unlike")
    public void unlike(@RequestParam Long postId, @RequestParam Long userId) {
        service.unlike(postId, userId);
    }

    @Operation(summary = "获取帖子点赞数", description = "根据帖子ID获取点赞数量")
    @GetMapping("/likeCount/{postId}")
    public int getLikeCount(@PathVariable Long postId) {
        return service.getLikeCount(postId);
    }
}
