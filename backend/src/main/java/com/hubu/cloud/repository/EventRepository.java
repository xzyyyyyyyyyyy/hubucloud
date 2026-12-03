package com.hubu.cloud.repository;

import com.hubu.cloud.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository<Event, Long> {
}
