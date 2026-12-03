package com.hubu.cloud.repository;

import com.hubu.cloud.entity.EventSignup;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EventSignupRepository extends JpaRepository<EventSignup, Long> {
    List<EventSignup> findByEventId(Long eventId);
    List<EventSignup> findByUserId(Long userId);
    int countByEventId(Long eventId);
}
