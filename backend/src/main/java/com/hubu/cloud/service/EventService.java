package com.hubu.cloud.service;

import com.hubu.cloud.entity.Event;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EventService {
    Event publish(Event event);
    Page<Event> list(Pageable pageable);
    Event getById(Long id);
}
