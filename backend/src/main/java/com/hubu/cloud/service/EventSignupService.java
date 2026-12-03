package com.hubu.cloud.service;

import com.hubu.cloud.entity.EventSignup;
import java.util.List;

public interface EventSignupService {
    EventSignup signup(EventSignup signup);
    List<EventSignup> listByEvent(Long eventId);
    List<EventSignup> listByUser(Long userId);
    int countByEvent(Long eventId);
}
