package com.manideep.claims.claims.dto;

import com.manideep.claims.claims.entity.ClaimStatus;

import java.util.UUID;

/** One row of the workload report: open claims per team, officer (null = unassigned) and status. */
public record WorkloadRow(String teamId, UUID officerId, ClaimStatus status, Long claims) {
}
