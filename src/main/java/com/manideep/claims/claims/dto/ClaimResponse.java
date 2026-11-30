package com.manideep.claims.claims.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record ClaimResponse(UUID id, String claimNumber, String type, String status, String teamId,
                            UUID claimantId, UUID assignedOfficerId, BigDecimal reserveAmount,
                            BigDecimal settledAmount, String description, LocalDate incidentDate,
                            Instant createdAt, Long version) {
}