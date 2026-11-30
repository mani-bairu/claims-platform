package com.manideep.claims.claims.service;

import com.manideep.claims.claims.dto.ClaimDetailResponse;
import com.manideep.claims.claims.dto.ClaimSummary;
import com.manideep.claims.claims.dto.ExposureRow;
import com.manideep.claims.claims.dto.WorkloadRow;
import com.manideep.claims.claims.entity.Claim;
import com.manideep.claims.claims.entity.ClaimStatus;
import com.manideep.claims.claims.mapper.ClaimMapper;
import com.manideep.claims.claims.repository.ClaimRepository;
import com.manideep.claims.claims.repository.ClaimStatusHistoryRepository;
import com.manideep.claims.shared.security.Role;
import com.manideep.claims.shared.security.UserPrincipal;
import com.manideep.claims.shared.web.ClaimNotFoundException;
import com.manideep.claims.shared.web.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)    // reads only: faster, and nothing can be saved by accident
public class ClaimQueryService {

    private final ClaimRepository claimRepository;
    private final ClaimStatusHistoryRepository historyRepository;
    private final ClaimMapper claimMapper;

    public PageResponse<ClaimSummary> myClaims(UUID claimantId, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100),
                Sort.by("createdAt").descending());           // newest first for the claimant
        return PageResponse.from(claimRepository.findByClaimantId(claimantId, pageable).map(claimMapper::toSummary));
    }

    public ClaimDetailResponse myClaimDetail(UUID claimId, UUID claimantId) {
        Claim claim = claimRepository.findByIdAndClaimantId(claimId, claimantId)    // not mine → 404
                .orElseThrow(() -> new ClaimNotFoundException(claimId));
        return detail(claim);
    }

    // ---------- staff ----------

    // Team's unassigned claims, OLDEST first (first come, first served). Managers pass ?teamId=
    public PageResponse<ClaimSummary> teamQueue(UserPrincipal user, String requestedTeamId, int page, int size) {
        String teamId;
        if (user.role() == Role.OFFICER) {
            teamId = user.teamId();
        } else if (requestedTeamId != null && !requestedTeamId.isBlank()) {
            teamId = requestedTeamId;
        } else {
            throw new IllegalArgumentException("teamId query parameter is required for managers");
        }
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100),
                Sort.by("createdAt").ascending());
        return PageResponse.from(claimRepository.findByTeamIdAndStatus(teamId, ClaimStatus.SUBMITTED, pageable)
                .map(claimMapper::toSummary));
    }

    // My open workload, oldest first
    public PageResponse<ClaimSummary> assignedTo(UUID officerId, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100),
                Sort.by("createdAt").ascending());
        return PageResponse.from(claimRepository.findByAssignedOfficerIdAndStatusIn(officerId, ClaimStatus.OPEN, pageable)
                .map(claimMapper::toSummary));
    }

    // Officers: own team only (other teams -> 404, so we don't reveal the claim exists). Managers: all.
    public ClaimDetailResponse staffClaimDetail(UUID claimId, UserPrincipal user) {
        Claim claim = claimRepository.findById(claimId).orElseThrow(() -> new ClaimNotFoundException(claimId));
        if (user.role() == Role.OFFICER && !claim.getTeamId().equals(user.teamId())) {
            throw new ClaimNotFoundException(claimId);
        }
        return detail(claim);
    }

    // ---------- figures for the reporting module ----------

    public List<ExposureRow> exposureByType() {
        return claimRepository.exposureByType(ClaimStatus.OPEN);
    }

    public List<WorkloadRow> workload() {
        return claimRepository.workload(ClaimStatus.OPEN);
    }

    // ---------- helpers ----------

    ClaimDetailResponse detail(Claim claim) {
        var history = historyRepository.findByClaimIdOrderByChangedAtAsc(claim.getId()).stream()
                .map(claimMapper::toHistoryResponse).toList();
        return new ClaimDetailResponse(claimMapper.toResponse(claim), history);
    }
}