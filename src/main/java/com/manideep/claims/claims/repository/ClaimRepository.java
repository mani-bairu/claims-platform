package com.manideep.claims.claims.repository;

import com.manideep.claims.claims.entity.Claim;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.Optional;
import java.util.UUID;

public interface ClaimRepository extends JpaRepository<Claim, UUID> {

    // Idempotency lookup: did this claimant already send this key?
    Optional<Claim> findByClaimantIdAndIdempotencyKey(UUID claimantId, String idempotencyKey);

    // Ownership built into the query: someone else's claim is simply not found
    Optional<Claim> findByIdAndClaimantId(UUID id, UUID claimantId);

    // add these imports: org.springframework.data.domain.Page, org.springframework.data.domain.Pageable
    Page<Claim> findByClaimantId(UUID claimantId, Pageable pageable);
}