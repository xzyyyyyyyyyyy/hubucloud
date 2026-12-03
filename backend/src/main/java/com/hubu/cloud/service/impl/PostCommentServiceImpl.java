package com.hubu.cloud.service.impl;

import com.hubu.cloud.entity.PostComment;
import com.hubu.cloud.repository.PostCommentRepository;
import com.hubu.cloud.service.PostCommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PostCommentServiceImpl implements PostCommentService {
    @Autowired
    private PostCommentRepository repository;

    @Override
    public PostComment comment(PostComment comment) {
        comment.setCreateTime(LocalDateTime.now());
        return repository.save(comment);
    }

    @Override
    public List<PostComment> listByPost(Long postId) {
        return repository.findByPostId(postId);
    }
}
