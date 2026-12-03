package com.hubu.cloud.service.impl;

import com.hubu.cloud.entity.EventSignup;
import com.hubu.cloud.repository.EventSignupRepository;
import com.hubu.cloud.service.EventSignupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class EventSignupServiceImpl implements EventSignupService {
    @Autowired
    private EventSignupRepository repository;

    @Override
    public EventSignup signup(EventSignup signup) {
        signup.setSignupTime(LocalDateTime.now());
        return repository.save(signup);
    }

    @Override
    public List<EventSignup> listByEvent(Long eventId) {
        return repository.findByEventId(eventId);
    }

    @Override
    public List<EventSignup> listByUser(Long userId) {
        return repository.findByUserId(userId);
    }

    @Override
    public int countByEvent(Long eventId) {
        return repository.countByEventId(eventId);
    }
}
