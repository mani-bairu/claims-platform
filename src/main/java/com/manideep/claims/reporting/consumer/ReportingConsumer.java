package com.manideep.claims.reporting.consumer;

import com.manideep.claims.reporting.dto.ExposureResponse;
import com.manideep.claims.reporting.service.ReportingService;
import com.manideep.claims.shared.kafka.ClaimEvent;
import com.manideep.claims.shared.kafka.EventTypes;
import com.manideep.claims.shared.kafka.KafkaTopics;
import com.manideep.claims.shared.websocket.LiveMessage;
import com.manideep.claims.shared.websocket.RealtimePublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.Set;

/**
 * CONSUMER, group "reporting-group". Receives the SAME events as the notification consumer
 * (different group = its own copy of every message).
 *
 * No duplicate check: recalculating the figures twice gives the same result ("naturally idempotent").
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ReportingConsumer {

    // Events that change exposure or workload
    private static final Set<String> AFFECTS_REPORTS = Set.of(
            EventTypes.CLAIM_SUBMITTED, EventTypes.CLAIM_ASSIGNED,
            EventTypes.CLAIM_SETTLED, EventTypes.CLAIM_REJECTED);

    private final ObjectMapper objectMapper;
    private final ReportingService reportingService;
    private final RealtimePublisher realtimePublisher;

    @KafkaListener(topics = KafkaTopics.CLAIM_EVENTS, groupId = KafkaTopics.GROUP_REPORTING)
    public void onMessage(String message) {
        ClaimEvent event = objectMapper.readValue(message, ClaimEvent.class);
        if (!AFFECTS_REPORTS.contains(event.eventType())) {
            return;
        }
        ExposureResponse exposure = reportingService.exposure();
        log.info("Exposure after {} {}: {} open claims, RM {}",
                event.eventType(), event.claimNumber(), exposure.openClaims(), exposure.totalExposure());
        // Signal the manager dashboard; the frontend reloads /api/staff/reports/* over REST
        realtimePublisher.toDashboard(new LiveMessage("REPORTS_CHANGED", event.claimId(), event.claimNumber(), null));
    }
}
