package com.hubu.cloud.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hubu.cloud.entity.PostComment;
import com.hubu.cloud.service.PostCommentService;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/post/comment")
public class PostCommentController {
    private final PostCommentService service;

    @Autowired
    public PostCommentController(PostCommentService service) {
        this.service = service;
    }

    @Operation(summary = "发表评论", description = "用户在帖子下发表评论")
    @PostMapping
    public PostComment comment(@RequestBody PostComment comment) {
        return service.comment(comment);
    }

    @Operation(summary = "获取帖子评论", description = "根据帖子ID获取评论列表")
    @GetMapping("/byPost/{postId}")
    public List<PostComment> listByPost(@PathVariable Long postId) {
        return service.listByPost(postId);
    }
}
