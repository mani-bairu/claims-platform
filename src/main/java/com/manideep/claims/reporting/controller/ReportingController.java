package com.manideep.claims.reporting.controller;

import com.manideep.claims.claims.dto.WorkloadRow;
import com.manideep.claims.reporting.dto.ExposureResponse;
import com.manideep.claims.reporting.service.ReportingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** MANAGER only (SecurityConfig: /api/staff/reports/**). */
@RestController
@RequestMapping("/api/staff/reports")
@RequiredArgsConstructor
public class ReportingController {

    private final ReportingService reportingService;

    @GetMapping("/exposure")
    public ExposureResponse exposure() {
        return reportingService.exposure();
    }

    @GetMapping("/workload")
    public List<WorkloadRow> workload() {
        return reportingService.workload();
    }
}
