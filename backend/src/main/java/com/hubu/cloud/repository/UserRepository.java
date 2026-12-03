package com.hubu.cloud.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.hubu.cloud.entity.User;

/**
 * 用户Repository
 *
 * @author hubu-cloud
 * @since 2024-01-01
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * 根据用户名查找用户
     */
    Optional<User> findByUsernameAndDeleted(String username, Integer deleted);

    /**
     * 根据邮箱查找用户
     */
    Optional<User> findByEmailAndDeleted(String email, Integer deleted);

    /**
     * 根据学号查找用户
     */
    Optional<User> findByStudentIdAndDeleted(String studentId, Integer deleted);

    /**
     * 检查用户名是否存在
     */
    boolean existsByUsernameAndDeleted(String username, Integer deleted);

    /**
     * 检查邮箱是否存在
     */
    boolean existsByEmailAndDeleted(String email, Integer deleted);

    /**
     * 根据状态分页查询用户
     */
    Page<User> findByStatusAndDeleted(Integer status, Integer deleted, Pageable pageable);

    /**
     * 根据删除状态分页查询所有用户
     */
    Page<User> findByDeleted(Integer deleted, Pageable pageable);

    /**
     * 根据学生状态分页查询用户
     */
    Page<User> findByIsStudentAndDeleted(Boolean isStudent, Integer deleted, Pageable pageable);

    /**
     * 根据黑卡状态分页查询用户
     */
    Page<User> findByIsBlueCardAndDeleted(Boolean isBlueCard, Integer deleted, Pageable pageable);

    /**
     * 根据权限状态分页查询用户
     */
    Page<User> findByPermissionStatusAndDeleted(Integer permissionStatus, Integer deleted, Pageable pageable);

    /**
     * 根据专业查询用户
     */
    Page<User> findByMajorContainingAndDeleted(String major, Integer deleted, Pageable pageable);

    /**
     * 根据入学年份查询用户
     */
    Page<User> findByGradeYearAndDeleted(Integer gradeYear, Integer deleted, Pageable pageable);

    /**
     * 模糊搜索用户
     */
    @Query("SELECT u FROM User u WHERE (u.username LIKE %:keyword% OR u.nickname LIKE %:keyword% OR u.email LIKE %:keyword%) AND u.deleted = :deleted")
    Page<User> findByKeywordAndDeleted(@Param("keyword") String keyword, @Param("deleted") Integer deleted, Pageable pageable);
    
    /**
     * 统计学生用户数量
     */
    Long countByIsStudentAndDeleted(Boolean isStudent, Integer deleted);
    
    /**
     * 统计黑卡用户数量
     */
    Long countByIsBlueCardAndDeleted(Boolean isBlueCard, Integer deleted);
}