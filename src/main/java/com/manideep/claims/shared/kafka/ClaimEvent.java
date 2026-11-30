package com.manideep.claims.shared.kafka;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ClaimEvent(
        UUID eventId,          // unique per event → consumers skip duplicates
        String eventType,
        Instant occurredAt,
        UUID actorId,          // who did it
        UUID claimId,
        String claimNumber,
        UUID claimantId,
        String teamId,
        UUID assignedOfficerId,
        String claimType,
        String status,
        BigDecimal amount,
        String note) {
}
