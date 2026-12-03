package com.hubu.cloud.service;

import com.hubu.cloud.entity.ExpressOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface ExpressOrderService {
    ExpressOrder publish(ExpressOrder order);
    ExpressOrder takeOrder(Long orderId, Long takerId);
    ExpressOrder finishOrder(Long orderId);
    ExpressOrder cancelOrder(Long orderId);
    Page<ExpressOrder> list(Pageable pageable);
    List<ExpressOrder> listByStatus(Integer status);
    List<ExpressOrder> listByPublisher(Long publisherId);
    List<ExpressOrder> listByTaker(Long takerId);
    ExpressOrder getById(Long id);
}
