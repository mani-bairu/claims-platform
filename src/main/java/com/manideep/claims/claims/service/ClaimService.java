package com.manideep.claims.claims.service;

import com.manideep.claims.claims.dto.ClaimResponse;
import com.manideep.claims.claims.dto.SettleRequest;
import com.manideep.claims.claims.dto.SubmitClaimRequest;
import com.manideep.claims.claims.entity.Claim;
import com.manideep.claims.claims.entity.ClaimNumberSeq;
import com.manideep.claims.claims.entity.ClaimStatus;
import com.manideep.claims.claims.entity.ClaimStatusHistory;
import com.manideep.claims.claims.mapper.ClaimMapper;
import com.manideep.claims.claims.repository.ClaimNumberSeqRepository;
import com.manideep.claims.claims.repository.ClaimRepository;
import com.manideep.claims.claims.repository.ClaimStatusHistoryRepository;
import com.manideep.claims.policy.entity.Policy;
import com.manideep.claims.policy.service.PolicyService;
import com.manideep.claims.shared.kafka.EventTypes;
import com.manideep.claims.shared.outbox.OutboxService;
import com.manideep.claims.shared.security.UserPrincipal;
import com.manideep.claims.shared.web.ClaimNotFoundException;
import com.manideep.claims.shared.web.InvalidClaimStateException;
import com.manideep.claims.shared.web.InvalidPolicyException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClaimService {

    private final ClaimRepository claimRepository;
    private final ClaimStatusHistoryRepository historyRepository;
    private final ClaimNumberSeqRepository claimNumberSeqRepository;
    private final PolicyService policyService;
    private final OutboxService outboxService;
    private final ClaimMapper claimMapper;

    // ======================= claimant: submit =======================

    @Transactional
    public ClaimResponse submit(SubmitClaimRequest req, UUID claimantId, String idempotencyKey) {
        if (idempotencyKey == null || idempotencyKey.isBlank() || idempotencyKey.length() > 100) {
            throw new IllegalArgumentException("Idempotency-Key must be 1 to 100 characters");
        }

        Optional<Claim> existing = claimRepository.findByClaimantIdAndIdempotencyKey(claimantId, idempotencyKey);
        if (existing.isPresent()) {
            return claimMapper.toResponse(existing.get());
        }

        Policy policy = policyService.requireActivePolicy(req.policyNumber(), claimantId);
        if (!policy.getType().name().equals(req.type().name())) {
            throw new InvalidPolicyException("Policy " + req.policyNumber() + " is a " + policy.getType() + " policy");
        }

        long next = claimNumberSeqRepository.save(new ClaimNumberSeq()).getId();
        String claimNumber = "CLM-" + (1000 + next);

        Claim claim = claimMapper.toNewEntity(req, claimantId, policy, claimNumber, idempotencyKey);
        claimRepository.save(claim);
        recordHistory(claim, null, ClaimStatus.SUBMITTED, claimantId, "Claim submitted");
        publish(claim, EventTypes.CLAIM_SUBMITTED, claimantId, claim.getReserveAmount(), null);

        log.info("Claim {} submitted by {}", claimNumber, claimantId);
        return claimMapper.toResponse(claim);
    }

    // ======================= claimant: reply to an info request =======================

    @Transactional
    public ClaimResponse respondToInfoRequest(UUID claimId, UUID claimantId, String message) {
        Claim claim = claimRepository.findByIdAndClaimantId(claimId, claimantId)
                .orElseThrow(() -> new ClaimNotFoundException(claimId));

        changeStatus(claim, ClaimStatus.UNDER_REVIEW, claimantId, message);
        publish(claim, EventTypes.INFO_PROVIDED, claimantId, null, message);
        return claimMapper.toResponse(claim);
    }

    // ======================= officer actions =======================

    @Transactional
    public ClaimResponse assign(UUID claimId, UserPrincipal officer) {
        Claim claim = load(claimId);
        if (!claim.getTeamId().equals(officer.teamId())) {
            throw new AccessDeniedException("This claim belongs to another team");
        }
        if (claim.getAssignedOfficerId() != null) {
            throw new InvalidClaimStateException("Claim " + claim.getClaimNumber() + " is already picked up");
        }
        claim.setAssignedOfficerId(officer.id());
        changeStatus(claim, ClaimStatus.UNDER_REVIEW, officer.id(), "Picked up");
        publish(claim, EventTypes.CLAIM_ASSIGNED, officer.id(), claim.getReserveAmount(), null);
        return claimMapper.toResponse(claim);
    }

    @Transactional
    public ClaimResponse requestInfo(UUID claimId, UserPrincipal officer, String message) {
        Claim claim = load(claimId);
        requireAssignee(claim, officer.id());
        changeStatus(claim, ClaimStatus.INFO_REQUESTED, officer.id(), message);
        publish(claim, EventTypes.INFO_REQUESTED, officer.id(), null, message);
        return claimMapper.toResponse(claim);
    }

    @Transactional
    public ClaimResponse settle(UUID claimId, UserPrincipal officer, SettleRequest req) {
        Claim claim = load(claimId);
        requireAssignee(claim, officer.id());
        changeStatus(claim, ClaimStatus.SETTLED, officer.id(), req.note());
        claim.setSettledAmount(req.settledAmount());
        publish(claim, EventTypes.CLAIM_SETTLED, officer.id(), req.settledAmount(), req.note());
        return claimMapper.toResponse(claim);
    }

    @Transactional
    public ClaimResponse reject(UUID claimId, UserPrincipal officer, String reason) {
        Claim claim = load(claimId);
        requireAssignee(claim, officer.id());
        changeStatus(claim, ClaimStatus.REJECTED, officer.id(), reason);
        publish(claim, EventTypes.CLAIM_REJECTED, officer.id(), null, reason);
        return claimMapper.toResponse(claim);
    }

    // ======================= helpers =======================

    // The single gate every status change passes through
    private void changeStatus(Claim claim, ClaimStatus target, UUID actorId, String note) {
        ClaimStatus from = claim.getStatus();
        if (!from.canMoveTo(target)) {
            throw new InvalidClaimStateException(
                    "Cannot move claim " + claim.getClaimNumber() + " from " + from + " to " + target);
        }
        claim.setStatus(target);
        recordHistory(claim, from, target, actorId, note);
    }

    private Claim load(UUID claimId) {
        return claimRepository.findById(claimId).orElseThrow(() -> new ClaimNotFoundException(claimId));
    }

    private void requireAssignee(Claim claim, UUID officerId) {
        if (!officerId.equals(claim.getAssignedOfficerId())) {
            throw new InvalidClaimStateException("Only the officer assigned to " + claim.getClaimNumber() + " can do this");
        }
    }

    private void recordHistory(Claim claim, ClaimStatus from, ClaimStatus to, UUID actorId, String note) {
        ClaimStatusHistory h = new ClaimStatusHistory();
        h.setClaimId(claim.getId());
        h.setFromStatus(from);
        h.setToStatus(to);
        h.setChangedBy(actorId);
        h.setNote(note);
        h.setChangedAt(Instant.now());
        historyRepository.save(h);
    }

    private void publish(Claim claim, String eventType, UUID actorId, BigDecimal amount, String note) {
        outboxService.addClaimEvent(claimMapper.toEvent(claim, eventType, actorId, amount, note));
    }
}