package com.hubu.cloud.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.hubu.cloud.entity.BlueCardAuthRecord;

@Repository
public interface BlueCardAuthRecordRepository extends JpaRepository<BlueCardAuthRecord, Long> {
    
    /**
     * 根据状态查询认证记录
     */
    List<BlueCardAuthRecord> findByStatus(Integer status);
    
    /**
     * 分页查询指定状态的认证记录
     */
    Page<BlueCardAuthRecord> findByStatus(Integer status, Pageable pageable);
    
    /**
     * 根据用户ID查询认证记录
     */
    List<BlueCardAuthRecord> findByUserId(Long userId);
    
    /**
     * 统计指定状态的记录数量
     */
    Long countByStatus(Integer status);
    
    /**
     * 查询待审核的认证记录
     */
    @Query("SELECT b FROM BlueCardAuthRecord b WHERE b.status = 0 ORDER BY b.createTime ASC")
    List<BlueCardAuthRecord> findPendingRecords();
    
    /**
     * 分页查询待审核的认证记录
     */
    @Query("SELECT b FROM BlueCardAuthRecord b WHERE b.status = 0 ORDER BY b.createTime ASC")
    Page<BlueCardAuthRecord> findPendingRecords(Pageable pageable);
    
    /**
     * 分页查询已通过的认证记录（需要二次审核）
     */
    @Query("SELECT b FROM BlueCardAuthRecord b WHERE b.status = 1 ORDER BY b.approvalTime DESC")
    Page<BlueCardAuthRecord> findApprovedRecords(Pageable pageable);
}
