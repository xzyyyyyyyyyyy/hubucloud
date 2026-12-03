package com.hubu.cloud.service.impl;

import com.hubu.cloud.entity.ExpressOrder;
import com.hubu.cloud.repository.ExpressOrderRepository;
import com.hubu.cloud.service.ExpressOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ExpressOrderServiceImpl implements ExpressOrderService {
    @Autowired
    private ExpressOrderRepository repository;

    @Override
    public ExpressOrder publish(ExpressOrder order) {
        order.setStatus(0); // 待接单
        order.setPublishTime(LocalDateTime.now());
        return repository.save(order);
    }

    @Override
    public ExpressOrder takeOrder(Long orderId, Long takerId) {
        ExpressOrder order = repository.findById(orderId).orElse(null);
        if (order != null && order.getStatus() == 0) {
            order.setStatus(1); // 已接单
            order.setTakerId(takerId);
            repository.save(order);
        }
        return order;
    }

    @Override
    public ExpressOrder finishOrder(Long orderId) {
        ExpressOrder order = repository.findById(orderId).orElse(null);
        if (order != null && order.getStatus() == 1) {
            order.setStatus(2); // 已完成
            order.setFinishTime(LocalDateTime.now());
            repository.save(order);
        }
        return order;
    }

    @Override
    public ExpressOrder cancelOrder(Long orderId) {
        ExpressOrder order = repository.findById(orderId).orElse(null);
        if (order != null && (order.getStatus() == 0 || order.getStatus() == 1)) {
            order.setStatus(3); // 已取消
            repository.save(order);
        }
        return order;
    }

    @Override
    public Page<ExpressOrder> list(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Override
    public List<ExpressOrder> listByStatus(Integer status) {
        return repository.findByStatus(status);
    }

    @Override
    public List<ExpressOrder> listByPublisher(Long publisherId) {
        return repository.findByPublisherId(publisherId);
    }

    @Override
    public List<ExpressOrder> listByTaker(Long takerId) {
        return repository.findByTakerId(takerId);
    }

    @Override
    public ExpressOrder getById(Long id) {
        return repository.findById(id).orElse(null);
    }
}
