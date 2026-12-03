package com.hubu.cloud.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.hubu.cloud.entity.FleaItem;
import com.hubu.cloud.entity.FleaTrade;

public interface FleaMarketService {
    FleaItem publish(FleaItem item);
    FleaItem update(FleaItem item);
    void delete(Long id);
    FleaItem getById(Long id);
    Page<FleaItem> list(Pageable pageable);
    Page<FleaItem> list(Pageable pageable, String category, String keyword, String condition, String sortBy);
    List<FleaItem> listByStatus(Integer status);
    List<FleaItem> listBySeller(Long sellerId);
    FleaTrade trade(Long itemId, Long buyerId);
    List<FleaTrade> listTradesByBuyer(Long buyerId);
    List<FleaTrade> listTradesBySeller(Long sellerId);
    List<FleaTrade> listTradesByItem(Long itemId);
}
