package com.manideep.claims.shared.outbox;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * THE PRODUCER ("the delivery boy").
 *
 * Every 500 ms: read unsent outbox rows -> send each to Kafka -> wait for Kafka's
 * confirmation -> mark it sent. If Kafka is down, rows stay unsent and are retried next run.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxPublisher {

    private final OutboxRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Value("${app.outbox.batch-size}")
    private int batchSize;

    @Scheduled(fixedDelayString = "${app.outbox.publish-interval-ms}")
    @Transactional
    public void publishPending() {
        List<OutboxEvent> rows = outboxRepository.lockNextBatch(batchSize);

        for (OutboxEvent row : rows) {
            try {
                // send(topic, key, value) returns a "receipt that arrives later";
                // .get(...) WAITS for it. No receipt within 5 s -> exception.
                SendResult<String, String> receipt = kafkaTemplate
                        .send(row.getTopic(), row.getMessageKey(), row.getPayload())
                        .get(5, TimeUnit.SECONDS);

                row.setSent(true);   // saved at commit (dirty checking), no save() call needed

                log.info("Published {} key={} partition={} offset={}",
                        row.getEventType(), row.getMessageKey(),
                        receipt.getRecordMetadata().partition(), receipt.getRecordMetadata().offset());

            } catch (Exception e) {
                log.warn("Kafka did not confirm event {}; will retry next run: {}", row.getId(), e.getMessage());
                break;   // stop to keep order; the remaining rows stay unsent
            }
        }
    }
}
