package com.manideep.claims.claims.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record SettleRequest(@NotNull @Positive BigDecimal settledAmount, @Size(max = 2000) String note) {
}