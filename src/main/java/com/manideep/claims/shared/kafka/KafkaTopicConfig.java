package com.manideep.claims.shared.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Creates the topics when the app starts (if they don't exist yet).
 *
 * partitions(3): up to 3 consumers in one group can work in parallel.
 * replicas(1):   one copy, because we run a single local Kafka broker (production: 3).
 */
@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic claimEventsTopic() {
        return TopicBuilder.name(KafkaTopics.CLAIM_EVENTS).partitions(3).replicas(1).build();
    }

    // Same partition count as the main topic: a failed message goes to the same partition number here.
    @Bean
    public NewTopic claimEventsDltTopic() {
        return TopicBuilder.name(KafkaTopics.CLAIM_EVENTS_DLT).partitions(3).replicas(1).build();
    }
}
