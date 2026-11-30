package com.manideep.claims.notifications.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

/**
 * An inbox message shown to a user. Built FROM a ClaimEvent, but not a copy of it:
 * it keeps only what is needed to show the message and link back to the claim.
 * Saved so offline users still see it when they log in.
 */
@Entity
@Table(name = "notifications", indexes = {
        @Index(name = "idx_notifications_user", columnList = "user_id, created_at"),
        @Index(name = "idx_notifications_team", columnList = "team_id, created_at")})
@Getter
@Setter
@NoArgsConstructor
public class Notification {

    @Id
    private UUID id;

    private UUID userId;        // for one person ...

    private String teamId;      // ... OR for a whole team

    private UUID claimId;       // clicking the notification opens this claim

    private String eventType;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String message;

    @Column(name = "is_read")
    private boolean read;

    private Instant createdAt;
}
