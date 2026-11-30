package com.manideep.claims.claims.dto;

import com.manideep.claims.claims.entity.ClaimType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SubmitClaimRequest(
        @NotBlank String policyNumber,
        @NotNull ClaimType type,
        @NotNull @PastOrPresent LocalDate incidentDate,
        @NotBlank @Size(max = 2000) String description,
        @NotNull @Positive BigDecimal estimatedAmount) {
}