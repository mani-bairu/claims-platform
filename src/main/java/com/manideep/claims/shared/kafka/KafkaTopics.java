package com.manideep.claims.shared.kafka;

public final class KafkaTopics {
    private KafkaTopics() {}

    public static final String CLAIM_EVENTS = "claim-events";
    public static final String CLAIM_EVENTS_DLT = "claim-events.DLT";

    public static final String GROUP_NOTIFICATIONS = "notification-group";
    public static final String GROUP_REPORTING = "reporting-group";
    public static final String GROUP_DLT = "dlt-group";
}
