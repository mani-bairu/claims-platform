package com.manideep.claims.claims.service;

import com.manideep.claims.claims.dto.ClaimResponse;
import com.manideep.claims.claims.dto.SubmitClaimRequest;
import com.manideep.claims.claims.entity.*;
import com.manideep.claims.claims.mapper.ClaimMapper;
import com.manideep.claims.claims.repository.ClaimNumberSeqRepository;
import com.manideep.claims.claims.repository.ClaimRepository;
import com.manideep.claims.claims.repository.ClaimStatusHistoryRepository;
import com.manideep.claims.policy.entity.Policy;
import com.manideep.claims.policy.service.PolicyService;
import com.manideep.claims.shared.kafka.EventTypes;
import com.manideep.claims.shared.outbox.OutboxService;
import com.manideep.claims.shared.web.InvalidPolicyException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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

    @Transactional   // claim + history + outbox: all saved together, or none
    public ClaimResponse submit(SubmitClaimRequest req, UUID claimantId, String idempotencyKey) {
        if (idempotencyKey == null || idempotencyKey.isBlank() || idempotencyKey.length() > 100) {
            throw new IllegalArgumentException("Idempotency-Key must be 1 to 100 characters");
        }

        // 1. Same claimant + same key = same claim → return it, create nothing
        Optional<Claim> existing = claimRepository.findByClaimantIdAndIdempotencyKey(claimantId, idempotencyKey);
        if (existing.isPresent()) {
            return claimMapper.toResponse(existing.get());
        }

        // 2. Policy must be Ali's, active, and the same type
        Policy policy = policyService.requireActivePolicy(req.policyNumber(), claimantId);
        if (!policy.getType().name().equals(req.type().name())) {
            throw new InvalidPolicyException("Policy " + req.policyNumber() + " is a " + policy.getType() + " policy");
        }

        // 3. Claim number from the counter table (unique even under concurrent requests)
        long next = claimNumberSeqRepository.save(new ClaimNumberSeq()).getId();
        String claimNumber = "CLM-" + (1000 + next);

        // 4. Save claim + history + outbox note
        Claim claim = claimMapper.toNewEntity(req, claimantId, policy, claimNumber, idempotencyKey);
        claimRepository.save(claim);
        recordHistory(claim, null, ClaimStatus.SUBMITTED, claimantId, "Claim submitted");
        publish(claim, EventTypes.CLAIM_SUBMITTED, claimantId, claim.getReserveAmount(), null);

        log.info("Claim {} submitted by {}", claimNumber, claimantId);
        return claimMapper.toResponse(claim);
    }

    // ---------- helpers (more actions use them in Step 5) ----------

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