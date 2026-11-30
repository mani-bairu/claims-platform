package com.manideep.claims.shared.kafka;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

/**
 * Watches the dead-letter topic. In a real company this would raise an alert;
 * here we log the failed message and why it failed (Spring adds the reason as a header).
 */
@Slf4j
@Component
public class DeadLetterConsumer {

    @KafkaListener(topics = KafkaTopics.CLAIM_EVENTS_DLT, groupId = KafkaTopics.GROUP_DLT)
    public void onFailedMessage(ConsumerRecord<String, String> record) {
        Header reason = record.headers().lastHeader(KafkaHeaders.DLT_EXCEPTION_MESSAGE);
        log.error("DEAD LETTER key={} reason={} value={}",
                record.key(),
                reason == null ? "-" : new String(reason.value(), StandardCharsets.UTF_8),
                record.value());
    }
}
