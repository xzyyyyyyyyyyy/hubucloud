package com.hubu.cloud.service.impl;

import com.hubu.cloud.entity.Post;
import com.hubu.cloud.entity.PostLike;
import com.hubu.cloud.repository.PostRepository;
import com.hubu.cloud.repository.PostLikeRepository;
import com.hubu.cloud.service.PostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PostServiceImpl implements PostService {
    @Autowired
    private PostRepository postRepository;
    @Autowired
    private PostLikeRepository likeRepository;

    @Override
    public Post publish(Post post) {
        post.setCreateTime(LocalDateTime.now());
        post.setStatus(0);
        post.setLikeCount(0L);
        post.setCommentCount(0L);
        return postRepository.save(post);
    }

    @Override
    public void delete(Long id) {
        postRepository.deleteById(id);
    }

    @Override
    public Post getById(Long id) {
        return postRepository.findById(id).orElse(null);
    }

    @Override
    public Page<Post> list(Pageable pageable) {
        return postRepository.findAll(pageable);
    }

    @Override
    public List<Post> listByUser(Long userId) {
        return postRepository.findByUserIdAndDeletedOrderByCreatedAtDesc(userId, 0, org.springframework.data.domain.Pageable.unpaged()).getContent();
    }

    @Override
    public void like(Long postId, Long userId) {
        if (!likeRepository.existsByPostIdAndUserId(postId, userId)) {
            PostLike like = new PostLike();
            like.setPostId(postId);
            like.setUserId(userId);
            like.setCreateTime(LocalDateTime.now());
            likeRepository.save(like);
            Post post = postRepository.findById(postId).orElse(null);
            if (post != null) {
                post.setLikeCount(post.getLikeCount() + 1);
                postRepository.save(post);
            }
        }
    }

    @Override
    public void unlike(Long postId, Long userId) {
        List<PostLike> likes = likeRepository.findByPostId(postId);
        for (PostLike like : likes) {
            if (like.getUserId().equals(userId)) {
                likeRepository.delete(like);
                Post post = postRepository.findById(postId).orElse(null);
                if (post != null && post.getLikeCount() > 0) {
                    post.setLikeCount(post.getLikeCount() - 1);
                    postRepository.save(post);
                }
                break;
            }
        }
    }

    @Override
    public int getLikeCount(Long postId) {
        Post post = postRepository.findById(postId).orElse(null);
        return post != null ? post.getLikeCount().intValue() : 0;
    }
}
