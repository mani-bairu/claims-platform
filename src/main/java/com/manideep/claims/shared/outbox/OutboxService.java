package com.manideep.claims.shared.outbox;

import com.manideep.claims.shared.kafka.ClaimEvent;
import com.manideep.claims.shared.kafka.KafkaTopics;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class OutboxService {

    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    // MANDATORY = must be called inside an existing transaction (the claim's), or Spring throws
    @Transactional(propagation = Propagation.MANDATORY)
    public void addClaimEvent(ClaimEvent event) {
        OutboxEvent row = new OutboxEvent();
        row.setId(event.eventId());
        row.setTopic(KafkaTopics.CLAIM_EVENTS);
        row.setMessageKey(event.claimId().toString());
        row.setEventType(event.eventType());
        row.setPayload(objectMapper.writeValueAsString(event));   // Java object → JSON (Jackson 3: no checked exception)
        row.setSent(false);
        row.setCreatedAt(Instant.now());
        outboxRepository.save(row);
    }
}
