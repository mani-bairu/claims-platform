package com.manideep.claims.shared.kafka;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;
import tools.jackson.core.JacksonException;

/**
 * What happens when ANY @KafkaListener method throws an exception:
 *
 *   retry 3 times, 1 second apart -> still failing -> copy the message to claim-events.DLT
 *   and move on to the next message (so one bad message never blocks the partition).
 *
 * Spring Boot attaches this bean to every listener automatically.
 */
@Slf4j
@Configuration
public class KafkaErrorConfig {

    @Bean
    public DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<String, String> kafkaTemplate) {
        // Default destination: "<original topic>.DLT", same partition number
        DeadLetterPublishingRecoverer sendToDlt = new DeadLetterPublishingRecoverer(kafkaTemplate);

        DefaultErrorHandler handler = new DefaultErrorHandler(sendToDlt, new FixedBackOff(1000L, 3));

        // Broken JSON never becomes valid: skip the retries, go straight to the DLT (Jackson 3 exception)
        handler.addNotRetryableExceptions(JacksonException.class);

        handler.setRetryListeners((record, ex, attempt) ->
                log.warn("Retry {} for message key={} offset={}: {}",
                        attempt, record.key(), record.offset(), ex.getMessage()));
        return handler;
    }
}
