package com.hubu.cloud.repository;

import com.hubu.cloud.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 帖子Repository
 *
 * @author hubu-cloud
 * @since 2024-01-01
 */
@Repository
public interface PostRepository extends JpaRepository<Post, Long> {

    /**
     * 查询热门帖子ID列表（如前10名）
     */
    @Query("SELECT p.id FROM Post p WHERE p.status = 1 AND p.deleted = 0 ORDER BY p.viewCount DESC, p.createdAt DESC")
    List<Long> findHotPostIds(org.springframework.data.domain.Pageable pageable);

    /**
     * 根据状态和删除标记查询帖子，按创建时间倒序
     */
    Page<Post> findByStatusAndDeletedOrderByCreatedAtDesc(Integer status, Integer deleted, Pageable pageable);

    /**
     * 根据用户ID查询帖子
     */
    Page<Post> findByUserIdAndDeletedOrderByCreatedAtDesc(Long userId, Integer deleted, Pageable pageable);

    /**
     * 根据分类ID查询帖子
     */
    Page<Post> findByCategoryIdAndStatusAndDeletedOrderByCreatedAtDesc(Long categoryId, Integer status, Integer deleted, Pageable pageable);

    /**
     * 根据标题模糊查询帖子
     */
    Page<Post> findByTitleContainingAndStatusAndDeletedOrderByCreatedAtDesc(String title, Integer status, Integer deleted, Pageable pageable);

    /**
     * 查询热门帖子（按浏览量排序）
     */
    @Query("SELECT p FROM Post p WHERE p.status = :status AND p.deleted = :deleted ORDER BY p.viewCount DESC, p.createdAt DESC")
    Page<Post> findHotPosts(@Param("status") Integer status, @Param("deleted") Integer deleted, Pageable pageable);

    /**
     * 查询最新帖子
     */
    @Query("SELECT p FROM Post p WHERE p.status = :status AND p.deleted = :deleted ORDER BY p.createdAt DESC")
    Page<Post> findLatestPosts(@Param("status") Integer status, @Param("deleted") Integer deleted, Pageable pageable);

    /**
     * 根据用户ID统计帖子数量
     */
    Long countByUserIdAndDeleted(Long userId, Integer deleted);

    /**
     * 根据分类ID统计帖子数量
     */
    Long countByCategoryIdAndStatusAndDeleted(Long categoryId, Integer status, Integer deleted);
}