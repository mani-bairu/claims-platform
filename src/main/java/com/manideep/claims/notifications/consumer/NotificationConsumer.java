package com.manideep.claims.notifications.consumer;

import com.manideep.claims.notifications.entity.Notification;
import com.manideep.claims.notifications.service.NotificationService;
import com.manideep.claims.shared.kafka.ClaimEvent;
import com.manideep.claims.shared.kafka.KafkaTopics;
import com.manideep.claims.shared.websocket.LiveMessage;
import com.manideep.claims.shared.websocket.RealtimePublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

/**
 * CONSUMER, group "notification-group". Spring calls onMessage automatically
 * for every message on claim-events.
 *
 *   JSON -> ClaimEvent -> duplicate check + save (one transaction, in the service)
 *                      -> THEN push WebSocket signals (after the commit)
 *
 * If this method throws, KafkaErrorConfig retries 3 times, then sends the message to the DLT.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationConsumer {

    private final ObjectMapper objectMapper;
    private final NotificationService notificationService;
    private final RealtimePublisher realtimePublisher;

    @KafkaListener(topics = KafkaTopics.CLAIM_EVENTS, groupId = KafkaTopics.GROUP_NOTIFICATIONS)
    public void onMessage(String message) {
        ClaimEvent event = objectMapper.readValue(message, ClaimEvent.class);   // JSON -> Java object

        List<Notification> created = notificationService.createFromEvent(event);   // committed when this returns

        // Push only what was saved. A duplicate created nothing, so nothing is pushed twice.
        for (Notification n : created) {
            LiveMessage signal = new LiveMessage(event.eventType(), event.claimId(), event.claimNumber(), n.getMessage());
            if (n.getUserId() != null) {
                realtimePublisher.toUser(n.getUserId(), signal);
            } else {
                realtimePublisher.toTeam(n.getTeamId(), signal);
            }
        }
        log.info("Handled {} for {}: {} notification(s)", event.eventType(), event.claimNumber(), created.size());
    }
}
