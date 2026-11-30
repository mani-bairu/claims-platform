package com.manideep.claims.notifications.service;

import com.manideep.claims.notifications.entity.Notification;
import com.manideep.claims.notifications.repository.NotificationRepository;
import com.manideep.claims.shared.kafka.ClaimEvent;
import com.manideep.claims.shared.kafka.EventTypes;
import com.manideep.claims.shared.kafka.KafkaTopics;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final ProcessedEventService processedEventService;

    /**
     * Called by NotificationConsumer for every event. ONE transaction:
     * duplicate check + save notifications, committed together.
     * Returns what was created (empty for a duplicate).
     */
    @Transactional
    public List<Notification> createFromEvent(ClaimEvent e) {
        if (!processedEventService.markIfFirstTime(KafkaTopics.GROUP_NOTIFICATIONS, e.eventId())) {
            log.info("Duplicate event {} ({}) - skipped", e.eventId(), e.eventType());
            return List.of();
        }

        List<Notification> created = new ArrayList<>();
        switch (e.eventType()) {
            case EventTypes.CLAIM_SUBMITTED -> {
                created.add(forUser(e.claimantId(), e, "We received your claim " + e.claimNumber()));
                created.add(forTeam(e.teamId(), e, "New " + e.claimType() + " claim " + e.claimNumber() + " is waiting"));
            }
            case EventTypes.CLAIM_ASSIGNED -> {
                created.add(forUser(e.claimantId(), e, "Your claim " + e.claimNumber() + " is now under review"));
                created.add(forTeam(e.teamId(), e, e.claimNumber() + " was picked up"));
            }
            case EventTypes.INFO_REQUESTED ->
                    created.add(forUser(e.claimantId(), e, "We need more information for " + e.claimNumber() + ": " + e.note()));
            case EventTypes.INFO_PROVIDED -> {
                if (e.assignedOfficerId() != null) {
                    created.add(forUser(e.assignedOfficerId(), e, "The claimant replied on " + e.claimNumber()));
                }
            }
            case EventTypes.CLAIM_SETTLED ->
                    created.add(forUser(e.claimantId(), e, "Your claim " + e.claimNumber() + " was settled for RM " + e.amount()));
            case EventTypes.CLAIM_REJECTED ->
                    created.add(forUser(e.claimantId(), e, "Your claim " + e.claimNumber() + " was not approved: " + e.note()));
            default -> log.info("No notification for event type {}", e.eventType());
        }
        return notificationRepository.saveAll(created);
    }

    // ---------- ClaimEvent -> Notification (only the fields a notification needs) ----------

    private Notification forUser(UUID userId, ClaimEvent e, String text) {
        Notification n = base(e, text);
        n.setUserId(userId);
        return n;
    }

    private Notification forTeam(String teamId, ClaimEvent e, String text) {
        Notification n = base(e, text);
        n.setTeamId(teamId);
        return n;
    }

    private Notification base(ClaimEvent e, String text) {
        Notification n = new Notification();
        n.setId(UUID.randomUUID());
        n.setClaimId(e.claimId());
        n.setEventType(e.eventType());
        n.setMessage(text);
        n.setRead(false);
        n.setCreatedAt(Instant.now());
        return n;
    }
}
