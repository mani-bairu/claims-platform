package com.manideep.claims.notifications.repository;

import com.manideep.claims.notifications.entity.ProcessedEvent;
import com.manideep.claims.notifications.entity.ProcessedEventId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessedEventRepository extends JpaRepository<ProcessedEvent, ProcessedEventId> {
}
