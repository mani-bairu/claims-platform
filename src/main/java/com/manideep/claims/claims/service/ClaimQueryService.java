package com.manideep.claims.claims.service;

import com.manideep.claims.claims.dto.ClaimDetailResponse;
import com.manideep.claims.claims.dto.ClaimSummary;
import com.manideep.claims.claims.entity.Claim;
import com.manideep.claims.claims.mapper.ClaimMapper;
import com.manideep.claims.claims.repository.ClaimRepository;
import com.manideep.claims.claims.repository.ClaimStatusHistoryRepository;
import com.manideep.claims.shared.web.ClaimNotFoundException;
import com.manideep.claims.shared.web.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    ClaimDetailResponse detail(Claim claim) {
        var history = historyRepository.findByClaimIdOrderByChangedAtAsc(claim.getId()).stream()
                .map(claimMapper::toHistoryResponse).toList();
        return new ClaimDetailResponse(claimMapper.toResponse(claim), history);
    }
}