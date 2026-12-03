package com.hubu.cloud.repository;

import com.hubu.cloud.entity.ExpressOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ExpressOrderRepository extends JpaRepository<ExpressOrder, Long> {
    List<ExpressOrder> findByStatus(Integer status);
    List<ExpressOrder> findByPublisherId(Long publisherId);
    List<ExpressOrder> findByTakerId(Long takerId);
}
