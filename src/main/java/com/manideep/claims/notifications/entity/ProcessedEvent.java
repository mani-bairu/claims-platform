package com.manideep.claims.notifications.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

/**
 * Which consumer has already handled which event (the duplicate check).
 * The consumer name is part of the key, so one consumer's work never makes another one skip.
 */
@Entity
@Table(name = "processed_events")
@IdClass(ProcessedEventId.class)
@Getter
@Setter
@NoArgsConstructor
public class ProcessedEvent {

    @Id
    private String consumerName;

    @Id
    private UUID eventId;

    private Instant processedAt;
}
