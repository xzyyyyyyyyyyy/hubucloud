package com.hubu.cloud.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.hubu.cloud.entity.FleaItem;
import com.hubu.cloud.entity.FleaTrade;
import com.hubu.cloud.entity.User;
import com.hubu.cloud.repository.FleaItemRepository;
import com.hubu.cloud.repository.FleaTradeRepository;
import com.hubu.cloud.repository.UserRepository;
import com.hubu.cloud.service.FleaMarketService;

@Service
public class FleaMarketServiceImpl implements FleaMarketService {
    @Autowired
    private FleaItemRepository itemRepository;
    @Autowired
    private FleaTradeRepository tradeRepository;
    @Autowired
    private UserRepository userRepository;

    @Override
    public FleaItem publish(FleaItem item) {
        // 获取当前登录用户信息
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<User> currentUserOpt = userRepository.findByUsernameAndDeleted(currentUsername, 0);
        
        if (!currentUserOpt.isPresent()) {
            throw new RuntimeException("用户不存在");
        }
        
        User currentUser = currentUserOpt.get();
        
        // 检查用户是否已通过学生认证
        if (!currentUser.getIsStudent()) {
            throw new RuntimeException("请先完成学生认证后再发布商品");
        }
        
        // 设置发布者信息
        item.setSellerId(currentUser.getId());
        item.setSellerName(currentUser.getNickname() != null && !currentUser.getNickname().isEmpty() 
            ? currentUser.getNickname() 
            : currentUser.getUsername());
        item.setSellerPhone(currentUser.getPhone());
        
        item.setStatus(1); // 在售
        item.setPublishTime(LocalDateTime.now());
        return itemRepository.save(item);
    }

    @Override
    public FleaItem update(FleaItem item) {
        return itemRepository.save(item);
    }

    @Override
    public void delete(Long id) {
        itemRepository.deleteById(id);
    }

    @Override
    public FleaItem getById(Long id) {
        return itemRepository.findById(id).orElse(null);
    }

    @Override
    public Page<FleaItem> list(Pageable pageable) {
        return itemRepository.findAll(pageable);
    }

    @Override
    public Page<FleaItem> list(Pageable pageable, String category, String keyword, String condition, String sortBy) {
        // 处理排序
        Sort sort = buildSort(sortBy);
        Pageable pageableWithSort = PageRequest.of(
            pageable.getPageNumber(), 
            pageable.getPageSize(), 
            sort
        );
        
        // 使用自定义查询方法
        return itemRepository.findByFilters(category, condition, keyword, pageableWithSort);
    }

    private Sort buildSort(String sortBy) {
        if (sortBy == null || sortBy.isEmpty()) {
            return Sort.by(Sort.Direction.DESC, "publishTime"); // 默认按发布时间降序
        }
        
        switch (sortBy) {
            case "price_asc":
                return Sort.by(Sort.Direction.ASC, "currentPrice");
            case "price_desc":
                return Sort.by(Sort.Direction.DESC, "currentPrice");
            case "time_desc":
                return Sort.by(Sort.Direction.DESC, "publishTime");
            default:
                return Sort.by(Sort.Direction.DESC, "publishTime");
        }
    }

    @Override
    public List<FleaItem> listByStatus(Integer status) {
        return itemRepository.findByStatus(status);
    }

    @Override
    public List<FleaItem> listBySeller(Long sellerId) {
        return itemRepository.findBySellerId(sellerId);
    }

    @Override
    public FleaTrade trade(Long itemId, Long buyerId) {
        FleaItem item = itemRepository.findById(itemId).orElse(null);
        if (item != null && item.getStatus() == 1) { // 在售状态
            item.setStatus(3); // 已售出
            itemRepository.save(item);
            FleaTrade trade = new FleaTrade();
            trade.setItemId(itemId);
            trade.setBuyerId(buyerId);
            trade.setSellerId(item.getSellerId());
            trade.setPrice(item.getCurrentPrice().doubleValue()); // 使用当前价格
            trade.setTradeTime(LocalDateTime.now());
            return tradeRepository.save(trade);
        }
        return null;
    }

    @Override
    public List<FleaTrade> listTradesByBuyer(Long buyerId) {
        return tradeRepository.findByBuyerId(buyerId);
    }

    @Override
    public List<FleaTrade> listTradesBySeller(Long sellerId) {
        return tradeRepository.findBySellerId(sellerId);
    }

    @Override
    public List<FleaTrade> listTradesByItem(Long itemId) {
        return tradeRepository.findByItemId(itemId);
    }
}
