package com.hubu.cloud.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.hubu.cloud.entity.AuthApplication;

/**
 * 认证申请Repository
 */
@Repository
public interface AuthApplicationRepository extends JpaRepository<AuthApplication, Long> {

    /**
     * 根据状态分页查询认证申请
     */
    Page<AuthApplication> findByStatusAndDeleted(Integer status, Integer deleted, Pageable pageable);

    /**
     * 根据类型分页查询认证申请
     */
    Page<AuthApplication> findByTypeAndDeleted(String type, Integer deleted, Pageable pageable);

    /**
     * 根据状态和类型分页查询认证申请
     */
    Page<AuthApplication> findByStatusAndTypeAndDeleted(Integer status, String type, Integer deleted, Pageable pageable);

    /**
     * 模糊搜索认证申请
     */
    @Query("SELECT a FROM AuthApplication a WHERE (a.username LIKE %:keyword% OR a.nickname LIKE %:keyword% OR a.studentId LIKE %:keyword%) AND a.deleted = :deleted")
    Page<AuthApplication> findByKeywordAndDeleted(@Param("keyword") String keyword, @Param("deleted") Integer deleted, Pageable pageable);

    /**
     * 根据用户ID查询认证申请
     */
    Page<AuthApplication> findByUserIdAndDeleted(Long userId, Integer deleted, Pageable pageable);

    /**
     * 根据用户ID和类型查询认证申请
     */
    Page<AuthApplication> findByUserIdAndTypeAndDeleted(Long userId, String type, Integer deleted, Pageable pageable);

    /**
     * 根据用户ID、类型、状态查询认证申请
     */
    Page<AuthApplication> findByUserIdAndTypeAndStatusAndDeleted(Long userId, String type, Integer status, Integer deleted, Pageable pageable);

    /**
     * 根据用户ID、类型、状态查询认证申请列表（不分页）
     */
    java.util.List<AuthApplication> findByUserIdAndTypeAndStatusAndDeleted(Long userId, String type, Integer status, Integer deleted);

    /**
     * 统计待审核的申请数量
     */
    Long countByStatusAndDeleted(Integer status, Integer deleted);

    /**
     * 根据类型统计待审核的申请数量
     */
    Long countByStatusAndTypeAndDeleted(Integer status, String type, Integer deleted);

    /**
     * 统计总申请数量
     */
    Long countByDeleted(Integer deleted);

    /**
     * 查询所有未删除的记录
     */
    Page<AuthApplication> findByDeleted(Integer deleted, Pageable pageable);
}
