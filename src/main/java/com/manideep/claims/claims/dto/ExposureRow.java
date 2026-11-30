package com.manideep.claims.claims.dto;

import com.manideep.claims.claims.entity.ClaimType;

import java.math.BigDecimal;

/** One row of the exposure report: open claims and their total reserve, per claim type. */
public record ExposureRow(ClaimType type, Long openClaims, BigDecimal exposure) {
}
