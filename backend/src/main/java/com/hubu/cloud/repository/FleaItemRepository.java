package com.hubu.cloud.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hubu.cloud.entity.FleaItem;

public interface FleaItemRepository extends JpaRepository<FleaItem, Long>, JpaSpecificationExecutor<FleaItem> {
    List<FleaItem> findByStatus(Integer status);
    List<FleaItem> findBySellerId(Long sellerId);
    
    @Query("SELECT f FROM FleaItem f WHERE " +
           "(:category IS NULL OR f.category = :category) AND " +
           "(:condition IS NULL OR f.condition = :condition) AND " +
           "(:keyword IS NULL OR f.title LIKE %:keyword% OR f.description LIKE %:keyword%)")
    Page<FleaItem> findByFilters(
        @Param("category") String category,
        @Param("condition") String condition, 
        @Param("keyword") String keyword,
        Pageable pageable
    );
}
