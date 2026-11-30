package com.manideep.claims.reporting.dto;

import com.manideep.claims.claims.dto.ExposureRow;

import java.math.BigDecimal;
import java.util.List;

/** Outstanding liability exposure = total reserve of all open claims. */
public record ExposureResponse(long openClaims, BigDecimal totalExposure, List<ExposureRow> byType) {
}
