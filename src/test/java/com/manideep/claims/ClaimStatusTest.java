package com.manideep.claims.claims.entity;

import org.junit.jupiter.api.Test;

import static com.manideep.claims.claims.entity.ClaimStatus.*;
import static org.assertj.core.api.Assertions.assertThat;

class ClaimStatusTest {

    @Test
    void allowedMoves() {
        assertThat(SUBMITTED.canMoveTo(UNDER_REVIEW)).isTrue();
        assertThat(UNDER_REVIEW.canMoveTo(INFO_REQUESTED)).isTrue();
        assertThat(INFO_REQUESTED.canMoveTo(UNDER_REVIEW)).isTrue();
        assertThat(UNDER_REVIEW.canMoveTo(SETTLED)).isTrue();
        assertThat(UNDER_REVIEW.canMoveTo(REJECTED)).isTrue();
    }

    @Test
    void cannotSkipReview() {
        assertThat(SUBMITTED.canMoveTo(SETTLED)).isFalse();
        assertThat(SUBMITTED.canMoveTo(REJECTED)).isFalse();
        assertThat(INFO_REQUESTED.canMoveTo(SETTLED)).isFalse();
    }

    @Test
    void finalStatusesCannotMove() {
        for (ClaimStatus target : ClaimStatus.values()) {
            assertThat(SETTLED.canMoveTo(target)).isFalse();
            assertThat(REJECTED.canMoveTo(target)).isFalse();
        }
    }
}