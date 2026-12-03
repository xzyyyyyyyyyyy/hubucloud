package com.hubu.cloud.service.impl;

import com.hubu.cloud.entity.Event;
import com.hubu.cloud.repository.EventRepository;
import com.hubu.cloud.service.EventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
public class EventServiceImpl implements EventService {
    @Autowired
    private EventRepository repository;

    @Override
    public Event publish(Event event) {
        event.setPublishTime(LocalDateTime.now());
        event.setStatus(0); // 未开始
        return repository.save(event);
    }

    @Override
    public Page<Event> list(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Override
    public Event getById(Long id) {
        return repository.findById(id).orElse(null);
    }
}
