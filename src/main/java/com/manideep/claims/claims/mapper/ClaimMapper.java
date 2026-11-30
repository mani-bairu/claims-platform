package com.manideep.claims.claims.mapper;

import com.manideep.claims.claims.dto.*;
import com.manideep.claims.claims.entity.*;
import com.manideep.claims.policy.entity.Policy;
import com.manideep.claims.shared.kafka.ClaimEvent;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Component
public class ClaimMapper {

    // Request + JWT user + DB policy → new Claim
    public Claim toNewEntity(SubmitClaimRequest req, UUID claimantId, Policy policy,
                             String claimNumber, String idempotencyKey) {
        Claim c = new Claim();
        c.setId(UUID.randomUUID());
        c.setClaimNumber(claimNumber);
        c.setClaimantId(claimantId);
        c.setPolicyId(policy.getId());
        c.setTeamId(policy.getTeamId());
        c.setType(req.type());
        c.setStatus(ClaimStatus.SUBMITTED);          // always starts here
        c.setReserveAmount(req.estimatedAmount());
        c.setDescription(req.description());
        c.setIncidentDate(req.incidentDate());
        c.setIdempotencyKey(idempotencyKey);
        c.setCreatedAt(Instant.now());
        return c;
    }

    public ClaimResponse toResponse(Claim c) {
        return new ClaimResponse(c.getId(), c.getClaimNumber(), c.getType().name(), c.getStatus().name(),
                c.getTeamId(), c.getClaimantId(), c.getAssignedOfficerId(), c.getReserveAmount(),
                c.getSettledAmount(), c.getDescription(), c.getIncidentDate(), c.getCreatedAt(), c.getVersion());
    }

    public ClaimSummary toSummary(Claim c) {
        return new ClaimSummary(c.getId(), c.getClaimNumber(), c.getType().name(), c.getStatus().name(),
                c.getReserveAmount(), c.getAssignedOfficerId(), c.getCreatedAt());
    }

    public HistoryEntryResponse toHistoryResponse(ClaimStatusHistory h) {
        return new HistoryEntryResponse(h.getFromStatus() == null ? null : h.getFromStatus().name(),
                h.getToStatus().name(), h.getChangedBy(), h.getNote(), h.getChangedAt());
    }

    // Claim → the Kafka event note
    public ClaimEvent toEvent(Claim c, String eventType, UUID actorId, BigDecimal amount, String note) {
        return new ClaimEvent(UUID.randomUUID(), eventType, Instant.now(), actorId,
                c.getId(), c.getClaimNumber(), c.getClaimantId(), c.getTeamId(), c.getAssignedOfficerId(),
                c.getType().name(), c.getStatus().name(), amount, note);
    }
}