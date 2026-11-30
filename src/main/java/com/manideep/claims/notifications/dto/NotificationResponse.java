package com.manideep.claims.notifications.dto;

import com.manideep.claims.notifications.entity.Notification;

import java.time.Instant;
import java.util.UUID;

public record NotificationResponse(UUID id, UUID claimId, String eventType, String message, boolean read, Instant createdAt) {

    public static NotificationResponse from(Notification n) {
        return new NotificationResponse(n.getId(), n.getClaimId(), n.getEventType(), n.getMessage(), n.isRead(), n.getCreatedAt());
    }
}
