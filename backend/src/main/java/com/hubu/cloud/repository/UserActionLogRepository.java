package com.hubu.cloud.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.hubu.cloud.entity.UserActionLog;

@Repository
public interface UserActionLogRepository extends JpaRepository<UserActionLog, Long> {
    
    /**
     * 根据用户ID查询行为日志
     */
    Page<UserActionLog> findByUserIdOrderByActionTimeDesc(Long userId, Pageable pageable);
    
    /**
     * 根据用户名查询行为日志
     */
    Page<UserActionLog> findByUsernameOrderByActionTimeDesc(String username, Pageable pageable);
    
    /**
     * 根据操作类型查询行为日志
     */
    Page<UserActionLog> findByActionTypeOrderByActionTimeDesc(String actionType, Pageable pageable);
    
    /**
     * 根据源IP查询行为日志
     */
    Page<UserActionLog> findBySourceIpOrderByActionTimeDesc(String sourceIp, Pageable pageable);
    
    /**
     * 根据时间范围查询行为日志
     */
    @Query("SELECT ual FROM UserActionLog ual WHERE ual.actionTime BETWEEN :startTime AND :endTime ORDER BY ual.actionTime DESC")
    Page<UserActionLog> findByActionTimeBetween(@Param("startTime") LocalDateTime startTime, 
                                               @Param("endTime") LocalDateTime endTime, 
                                               Pageable pageable);
    
    /**
     * 查询高风险操作日志
     */
    Page<UserActionLog> findByRiskLevelInOrderByActionTimeDesc(List<String> riskLevels, Pageable pageable);
    
    /**
     * 查询失败的操作
     */
    Page<UserActionLog> findByIsSuccessFalseOrderByActionTimeDesc(Pageable pageable);
    
    /**
     * 根据用户ID和操作类型查询
     */
    List<UserActionLog> findByUserIdAndActionTypeOrderByActionTimeDesc(Long userId, String actionType);
    
    /**
     * 根据用户ID和时间范围查询
     */
    @Query("SELECT ual FROM UserActionLog ual WHERE ual.userId = :userId AND ual.actionTime BETWEEN :startTime AND :endTime ORDER BY ual.actionTime DESC")
    List<UserActionLog> findByUserIdAndActionTimeBetween(@Param("userId") Long userId,
                                                        @Param("startTime") LocalDateTime startTime,
                                                        @Param("endTime") LocalDateTime endTime);
    
    /**
     * 统计指定时间范围内的操作次数
     */
    @Query("SELECT COUNT(ual) FROM UserActionLog ual WHERE ual.actionTime BETWEEN :startTime AND :endTime")
    Long countByActionTimeBetween(@Param("startTime") LocalDateTime startTime, 
                                 @Param("endTime") LocalDateTime endTime);
    
    /**
     * 统计用户在指定时间范围内的操作次数
     */
    @Query("SELECT COUNT(ual) FROM UserActionLog ual WHERE ual.userId = :userId AND ual.actionTime BETWEEN :startTime AND :endTime")
    Long countByUserIdAndActionTimeBetween(@Param("userId") Long userId,
                                          @Param("startTime") LocalDateTime startTime, 
                                          @Param("endTime") LocalDateTime endTime);
    
    /**
     * 统计IP在指定时间范围内的操作次数
     */
    @Query("SELECT COUNT(ual) FROM UserActionLog ual WHERE ual.sourceIp = :sourceIp AND ual.actionTime BETWEEN :startTime AND :endTime")
    Long countBySourceIpAndActionTimeBetween(@Param("sourceIp") String sourceIp,
                                            @Param("startTime") LocalDateTime startTime, 
                                            @Param("endTime") LocalDateTime endTime);
    
    /**
     * 获取最近的登录记录
     */
    @Query("SELECT ual FROM UserActionLog ual WHERE ual.userId = :userId AND ual.actionType = 'LOGIN' AND ual.isSuccess = true ORDER BY ual.actionTime DESC")
    List<UserActionLog> findRecentLoginsByUserId(@Param("userId") Long userId, Pageable pageable);
    
    /**
     * 获取异常登录记录（失败的登录尝试）
     */
    @Query("SELECT ual FROM UserActionLog ual WHERE ual.actionType = 'LOGIN' AND ual.isSuccess = false AND ual.actionTime >= :since ORDER BY ual.actionTime DESC")
    List<UserActionLog> findFailedLoginsRecently(@Param("since") LocalDateTime since);
    
    /**
     * 查询可疑行为（短时间内大量操作）
     */
    @Query(value = "SELECT source_ip, COUNT(*) as request_count FROM user_action_logs " +
                   "WHERE action_time >= :since " +
                   "GROUP BY source_ip " +
                   "HAVING COUNT(*) > :threshold " +
                   "ORDER BY request_count DESC", 
           nativeQuery = true)
    List<Object[]> findSuspiciousIPs(@Param("since") LocalDateTime since, 
                                    @Param("threshold") Long threshold);
    
    /**
     * 删除指定时间之前的日志（数据清理）
     */
    @Modifying
    @Query("DELETE FROM UserActionLog ual WHERE ual.actionTime < :cutoffTime")
    int deleteLogsOlderThan(@Param("cutoffTime") LocalDateTime cutoffTime);
    
    /**
     * 复合查询：根据多个条件查询
     */
    @Query("SELECT ual FROM UserActionLog ual WHERE " +
           "(:userId IS NULL OR ual.userId = :userId) AND " +
           "(:actionType IS NULL OR ual.actionType = :actionType) AND " +
           "(:sourceIp IS NULL OR ual.sourceIp = :sourceIp) AND " +
           "(:riskLevel IS NULL OR ual.riskLevel = :riskLevel) AND " +
           "(:isSuccess IS NULL OR ual.isSuccess = :isSuccess) AND " +
           "(:startTime IS NULL OR ual.actionTime >= :startTime) AND " +
           "(:endTime IS NULL OR ual.actionTime <= :endTime) " +
           "ORDER BY ual.actionTime DESC")
    Page<UserActionLog> findByMultipleConditions(@Param("userId") Long userId,
                                                @Param("actionType") String actionType,
                                                @Param("sourceIp") String sourceIp,
                                                @Param("riskLevel") String riskLevel,
                                                @Param("isSuccess") Boolean isSuccess,
                                                @Param("startTime") LocalDateTime startTime,
                                                @Param("endTime") LocalDateTime endTime,
                                                Pageable pageable);
    /**
     * 删除指定时间之前的日志记录
     */
    @Modifying
    @Query("DELETE FROM UserActionLog u WHERE u.actionTime < :cutoffTime")
    int deleteByActionTimeBefore(@Param("cutoffTime") LocalDateTime cutoffTime);
    
    /**
     * 统计指定时间之后的日志记录数量
     */
    @Query("SELECT COUNT(u) FROM UserActionLog u WHERE u.actionTime > :afterTime")
    long countByActionTimeAfter(@Param("afterTime") LocalDateTime afterTime);
}
