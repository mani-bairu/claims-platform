package com.manideep.claims.shared.kafka;

public final class EventTypes {
    private EventTypes() {}

    public static final String CLAIM_SUBMITTED = "CLAIM_SUBMITTED";
    public static final String CLAIM_ASSIGNED = "CLAIM_ASSIGNED";
    public static final String INFO_REQUESTED = "INFO_REQUESTED";
    public static final String INFO_PROVIDED = "INFO_PROVIDED";
    public static final String CLAIM_SETTLED = "CLAIM_SETTLED";
    public static final String CLAIM_REJECTED = "CLAIM_REJECTED";
}
