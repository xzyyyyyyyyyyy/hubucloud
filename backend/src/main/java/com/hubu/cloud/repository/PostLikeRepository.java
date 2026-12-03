package com.hubu.cloud.repository;

import com.hubu.cloud.entity.PostLike;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PostLikeRepository extends JpaRepository<PostLike, Long> {
    List<PostLike> findByPostId(Long postId);
    List<PostLike> findByUserId(Long userId);
    boolean existsByPostIdAndUserId(Long postId, Long userId);
}
