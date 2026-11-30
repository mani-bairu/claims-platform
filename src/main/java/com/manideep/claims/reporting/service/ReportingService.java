package com.manideep.claims.reporting.service;

import com.manideep.claims.claims.dto.ExposureRow;
import com.manideep.claims.claims.dto.WorkloadRow;
import com.manideep.claims.claims.service.ClaimQueryService;
import com.manideep.claims.reporting.dto.ExposureResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * Manager figures. Reads through the claims module's public ClaimQueryService,
 * never the claims repository directly (module boundary).
 *
 * Simple version: SQL SUM over open claims. Scale-up version: a summary table updated from events.
 */
@Service
@RequiredArgsConstructor
public class ReportingService {

    private final ClaimQueryService claimQueryService;

    public ExposureResponse exposure() {
        List<ExposureRow> rows = claimQueryService.exposureByType();
        long open = rows.stream().mapToLong(ExposureRow::openClaims).sum();
        BigDecimal total = rows.stream().map(ExposureRow::exposure).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new ExposureResponse(open, total, rows);
    }

    public List<WorkloadRow> workload() {
        return claimQueryService.workload();
    }
}
