package com.manideep.claims.claims.repository;

import com.manideep.claims.claims.entity.Claim;
import com.manideep.claims.claims.entity.ClaimStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public interface ClaimRepository extends JpaRepository<Claim, UUID> {

    // Idempotency lookup: did this claimant already send this key?
    Optional<Claim> findByClaimantIdAndIdempotencyKey(UUID claimantId, String idempotencyKey);

    // Ownership built into the query: someone else's claim is simply not found
    Optional<Claim> findByIdAndClaimantId(UUID id, UUID claimantId);

    // Claimant's own claims, paged
    Page<Claim> findByClaimantId(UUID claimantId, Pageable pageable);

    // Team queue: claims waiting to be picked up
    Page<Claim> findByTeamIdAndStatus(String teamId, ClaimStatus status, Pageable pageable);

    // An officer's own open claims
    Page<Claim> findByAssignedOfficerIdAndStatusIn(UUID officerId, Collection<ClaimStatus> statuses, Pageable pageable);
}