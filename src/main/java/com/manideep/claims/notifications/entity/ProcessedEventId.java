package com.manideep.claims.notifications.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.UUID;

/** Two-column primary key: (consumerName, eventId). */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProcessedEventId implements Serializable {
    private String consumerName;
    private UUID eventId;
}
