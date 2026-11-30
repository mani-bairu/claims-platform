package com.manideep.claims.claims.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ClaimSummary(UUID id, String claimNumber, String type, String status,
                           BigDecimal reserveAmount, UUID assignedOfficerId, Instant createdAt) {
}