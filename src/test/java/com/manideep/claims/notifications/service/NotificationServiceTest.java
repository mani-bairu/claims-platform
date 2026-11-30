package com.manideep.claims.notifications.service;

import com.manideep.claims.notifications.entity.Notification;
import com.manideep.claims.notifications.repository.NotificationRepository;
import com.manideep.claims.shared.kafka.ClaimEvent;
import com.manideep.claims.shared.kafka.EventTypes;
import com.manideep.claims.shared.kafka.KafkaTopics;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock NotificationRepository notificationRepository;
    @Mock ProcessedEventService processedEventService;
    @InjectMocks NotificationService notificationService;

    @Test
    void firstTime_createsClaimantAndTeamNotifications() {
        ClaimEvent event = submittedEvent();
        when(processedEventService.markIfFirstTime(KafkaTopics.GROUP_NOTIFICATIONS, event.eventId())).thenReturn(true);
        when(notificationRepository.saveAll(any())).thenAnswer(inv -> inv.getArgument(0));

        List<Notification> created = notificationService.createFromEvent(event);

        assertThat(created).hasSize(2);
        assertThat(created.get(0).getUserId()).isEqualTo(event.claimantId());
        assertThat(created.get(1).getTeamId()).isEqualTo("motor-team");
    }

    @Test
    void duplicateEvent_createsNothing() {
        ClaimEvent event = submittedEvent();
        when(processedEventService.markIfFirstTime(KafkaTopics.GROUP_NOTIFICATIONS, event.eventId())).thenReturn(false);

        List<Notification> created = notificationService.createFromEvent(event);

        assertThat(created).isEmpty();
        verify(notificationRepository, never()).saveAll(any());
    }

    private ClaimEvent submittedEvent() {
        UUID ali = UUID.fromString("11111111-1111-1111-1111-111111111111");
        return new ClaimEvent(UUID.randomUUID(), EventTypes.CLAIM_SUBMITTED, Instant.now(), ali,
                UUID.randomUUID(), "CLM-1001", ali, "motor-team", null, "MOTOR", "SUBMITTED",
                new BigDecimal("3000"), null);
    }
}
