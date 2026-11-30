package com.manideep.claims.claims.entity;

import java.util.EnumSet;
import java.util.Set;

public enum ClaimStatus {
    SUBMITTED,
    UNDER_REVIEW,
    INFO_REQUESTED,
    SETTLED,
    REJECTED;

    // Statuses that still count towards exposure
    public static final Set<ClaimStatus> OPEN = EnumSet.of(SUBMITTED, UNDER_REVIEW, INFO_REQUESTED);

    // The only allowed moves
    public boolean canMoveTo(ClaimStatus target) {
        return switch (this) {
            case SUBMITTED -> target == UNDER_REVIEW;
            case UNDER_REVIEW -> target == INFO_REQUESTED || target == SETTLED || target == REJECTED;
            case INFO_REQUESTED -> target == UNDER_REVIEW;
            case SETTLED, REJECTED -> false;      // final
        };
    }

    public boolean isOpen() {
        return OPEN.contains(this);
    }
}
