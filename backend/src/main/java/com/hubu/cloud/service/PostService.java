package com.hubu.cloud.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.hubu.cloud.entity.Post;

public interface PostService {
    Post publish(Post post);
    void delete(Long id);
    Post getById(Long id);
    Page<Post> list(Pageable pageable);
    List<Post> listByUser(Long userId);
    void like(Long postId, Long userId);
    void unlike(Long postId, Long userId);
    int getLikeCount(Long postId);
}
