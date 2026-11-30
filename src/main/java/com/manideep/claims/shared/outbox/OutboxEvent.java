package com.manideep.claims.shared.outbox;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "outbox_events", indexes = @Index(name = "idx_outbox_unsent", columnList = "sent, created_at"))
@Getter
@Setter
@NoArgsConstructor
public class OutboxEvent {

    @Id
    private UUID id;                 // = eventId

    private String topic;            // "claim-events"

    private String messageKey;       // claimId → Kafka key (keeps one claim's events in order)

    private String eventType;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String payload;          // ClaimEvent as JSON

    private boolean sent;            // false = waiting to be sent

    private Instant createdAt;
}
