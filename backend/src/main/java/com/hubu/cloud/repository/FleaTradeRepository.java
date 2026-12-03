package com.hubu.cloud.repository;

import com.hubu.cloud.entity.FleaTrade;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FleaTradeRepository extends JpaRepository<FleaTrade, Long> {
    List<FleaTrade> findByBuyerId(Long buyerId);
    List<FleaTrade> findBySellerId(Long sellerId);
    List<FleaTrade> findByItemId(Long itemId);
}
