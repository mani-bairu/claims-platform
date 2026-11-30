package com.manideep.claims.notifications.consumer;

import com.manideep.claims.notifications.entity.Notification;
import com.manideep.claims.notifications.service.NotificationService;
import com.manideep.claims.shared.kafka.ClaimEvent;
import com.manideep.claims.shared.kafka.KafkaTopics;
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
 *
 * If this method throws, KafkaErrorConfig retries 3 times, then sends the message to the DLT.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationConsumer {

    private final ObjectMapper objectMapper;
    private final NotificationService notificationService;

    @KafkaListener(topics = KafkaTopics.CLAIM_EVENTS, groupId = KafkaTopics.GROUP_NOTIFICATIONS)
    public void onMessage(String message) {
        ClaimEvent event = objectMapper.readValue(message, ClaimEvent.class);   // JSON -> Java object

        List<Notification> created = notificationService.createFromEvent(event);   // committed when this returns

        log.info("Handled {} for {}: {} notification(s)", event.eventType(), event.claimNumber(), created.size());
        // Step 8 adds: push a WebSocket signal for each created notification (after the commit)
    }
}
