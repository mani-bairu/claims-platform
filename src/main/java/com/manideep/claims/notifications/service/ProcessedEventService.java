package com.manideep.claims.notifications.service;

import com.manideep.claims.notifications.entity.ProcessedEvent;
import com.manideep.claims.notifications.entity.ProcessedEventId;
import com.manideep.claims.notifications.repository.ProcessedEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * Consumer idempotency: "have I (this consumer) already handled this event?"
 * Runs INSIDE the caller's transaction, so "mark as processed" and "do the work"
 * are committed together (or rolled back together).
 */
@Service
@RequiredArgsConstructor
public class ProcessedEventService {

    private final ProcessedEventRepository repository;

    // true = first time, go ahead. false = duplicate, skip.
    @Transactional(propagation = Propagation.MANDATORY)
    public boolean markIfFirstTime(String consumerName, UUID eventId) {
        if (repository.existsById(new ProcessedEventId(consumerName, eventId))) {
            return false;
        }
        ProcessedEvent processed = new ProcessedEvent();
        processed.setConsumerName(consumerName);
        processed.setEventId(eventId);
        processed.setProcessedAt(Instant.now());
        repository.save(processed);
        return true;
    }
}
