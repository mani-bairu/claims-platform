package com.manideep.claims.claims.service;

import com.manideep.claims.claims.dto.ClaimResponse;
import com.manideep.claims.claims.dto.SettleRequest;
import com.manideep.claims.claims.dto.SubmitClaimRequest;
import com.manideep.claims.claims.entity.Claim;
import com.manideep.claims.claims.entity.ClaimNumberSeq;
import com.manideep.claims.claims.entity.ClaimStatus;
import com.manideep.claims.claims.entity.ClaimType;
import com.manideep.claims.claims.mapper.ClaimMapper;
import com.manideep.claims.claims.repository.ClaimNumberSeqRepository;
import com.manideep.claims.claims.repository.ClaimRepository;
import com.manideep.claims.claims.repository.ClaimStatusHistoryRepository;
import com.manideep.claims.policy.entity.Policy;
import com.manideep.claims.policy.entity.PolicyType;
import com.manideep.claims.policy.service.PolicyService;
import com.manideep.claims.shared.kafka.ClaimEvent;
import com.manideep.claims.shared.kafka.EventTypes;
import com.manideep.claims.shared.outbox.OutboxService;
import com.manideep.claims.shared.security.Role;
import com.manideep.claims.shared.security.UserPrincipal;
import com.manideep.claims.shared.web.InvalidClaimStateException;
import com.manideep.claims.shared.web.InvalidPolicyException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClaimServiceTest {

    private static final UUID ALI = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UserPrincipal SITI =
            new UserPrincipal(UUID.fromString("22222222-2222-2222-2222-222222222222"), "siti@demo.com", Role.OFFICER, "motor-team");
    private static final UserPrincipal RAJ =
            new UserPrincipal(UUID.fromString("33333333-3333-3333-3333-333333333333"), "raj@demo.com", Role.OFFICER, "motor-team");
    private static final UserPrincipal MEI =
            new UserPrincipal(UUID.fromString("44444444-4444-4444-4444-444444444444"), "mei@demo.com", Role.OFFICER, "property-team");

    @Mock ClaimRepository claimRepository;
    @Mock ClaimStatusHistoryRepository historyRepository;
    @Mock ClaimNumberSeqRepository claimNumberSeqRepository;
    @Mock PolicyService policyService;
    @Mock OutboxService outboxService;

    ClaimService claimService;

    @BeforeEach
    void setUp() {
        claimService = new ClaimService(claimRepository, historyRepository, claimNumberSeqRepository,
                policyService, outboxService, new ClaimMapper());
    }

    // ---------- submit ----------

    @Test
    void submit_savesClaimHistoryAndOutboxEvent() {
        when(claimRepository.findByClaimantIdAndIdempotencyKey(ALI, "key-1")).thenReturn(Optional.empty());
        when(policyService.requireActivePolicy("MOT-1001", ALI)).thenReturn(policy(PolicyType.MOTOR));
        ClaimNumberSeq seq = mock(ClaimNumberSeq.class);
        when(seq.getId()).thenReturn(1L);
        when(claimNumberSeqRepository.save(any(ClaimNumberSeq.class))).thenReturn(seq);

        ClaimResponse result = claimService.submit(request(ClaimType.MOTOR), ALI, "key-1");

        assertThat(result.claimNumber()).isEqualTo("CLM-1001");
        assertThat(result.status()).isEqualTo("SUBMITTED");
        assertThat(result.teamId()).isEqualTo("motor-team");
        verify(claimRepository).save(any(Claim.class));
        verify(historyRepository).save(any());

        ArgumentCaptor<ClaimEvent> event = ArgumentCaptor.forClass(ClaimEvent.class);
        verify(outboxService).addClaimEvent(event.capture());
        assertThat(event.getValue().eventType()).isEqualTo(EventTypes.CLAIM_SUBMITTED);
    }

    @Test
    void submit_sameIdempotencyKey_returnsExistingClaim() {
        Claim existing = claim(ClaimStatus.SUBMITTED, null);
        when(claimRepository.findByClaimantIdAndIdempotencyKey(ALI, "key-1")).thenReturn(Optional.of(existing));

        ClaimResponse result = claimService.submit(request(ClaimType.MOTOR), ALI, "key-1");

        assertThat(result.id()).isEqualTo(existing.getId());
        verify(claimRepository, never()).save(any());
        verifyNoInteractions(policyService, outboxService);
    }

    @Test
    void submit_policyTypeDoesNotMatch_isRejected() {
        when(claimRepository.findByClaimantIdAndIdempotencyKey(ALI, "key-2")).thenReturn(Optional.empty());
        when(policyService.requireActivePolicy("MOT-1001", ALI)).thenReturn(policy(PolicyType.MOTOR));

        assertThatThrownBy(() -> claimService.submit(request(ClaimType.PROPERTY), ALI, "key-2"))
                .isInstanceOf(InvalidPolicyException.class);
        verifyNoInteractions(outboxService);
    }

    // ---------- officer actions ----------

    @Test
    void assign_movesToUnderReview() {
        Claim claim = claim(ClaimStatus.SUBMITTED, null);
        when(claimRepository.findById(claim.getId())).thenReturn(Optional.of(claim));

        ClaimResponse result = claimService.assign(claim.getId(), SITI);

        assertThat(result.status()).isEqualTo("UNDER_REVIEW");
        assertThat(result.assignedOfficerId()).isEqualTo(SITI.id());
        verify(outboxService).addClaimEvent(any());
    }

    @Test
    void assign_alreadyPickedUp_isRejected() {
        Claim claim = claim(ClaimStatus.UNDER_REVIEW, SITI.id());
        when(claimRepository.findById(claim.getId())).thenReturn(Optional.of(claim));

        assertThatThrownBy(() -> claimService.assign(claim.getId(), RAJ))
                .isInstanceOf(InvalidClaimStateException.class)
                .hasMessageContaining("already picked up");
    }

    @Test
    void assign_otherTeam_isDenied() {
        Claim claim = claim(ClaimStatus.SUBMITTED, null);
        when(claimRepository.findById(claim.getId())).thenReturn(Optional.of(claim));

        assertThatThrownBy(() -> claimService.assign(claim.getId(), MEI))
                .isInstanceOf(org.springframework.security.access.AccessDeniedException.class);
    }

    @Test
    void settle_byAssignedOfficer_movesToSettled() {
        Claim claim = claim(ClaimStatus.UNDER_REVIEW, SITI.id());
        when(claimRepository.findById(claim.getId())).thenReturn(Optional.of(claim));

        ClaimResponse result = claimService.settle(claim.getId(), SITI, new SettleRequest(new BigDecimal("2800"), "ok"));

        assertThat(result.status()).isEqualTo("SETTLED");
        assertThat(result.settledAmount()).isEqualByComparingTo("2800");
    }

    @Test
    void settle_byOtherOfficer_isRejected() {
        Claim claim = claim(ClaimStatus.UNDER_REVIEW, SITI.id());
        when(claimRepository.findById(claim.getId())).thenReturn(Optional.of(claim));

        assertThatThrownBy(() -> claimService.settle(claim.getId(), RAJ, new SettleRequest(BigDecimal.TEN, null)))
                .isInstanceOf(InvalidClaimStateException.class);
        assertThat(claim.getStatus()).isEqualTo(ClaimStatus.UNDER_REVIEW);
    }

    @Test
    void reject_settledClaim_isRejected() {
        Claim claim = claim(ClaimStatus.SETTLED, SITI.id());
        when(claimRepository.findById(claim.getId())).thenReturn(Optional.of(claim));

        assertThatThrownBy(() -> claimService.reject(claim.getId(), SITI, "too late"))
                .isInstanceOf(InvalidClaimStateException.class)
                .hasMessageContaining("from SETTLED to REJECTED");
    }

    // ---------- test data ----------

    private SubmitClaimRequest request(ClaimType type) {
        return new SubmitClaimRequest("MOT-1001", type, LocalDate.now().minusDays(1),
                "Rear bumper damaged", new BigDecimal("3000"));
    }

    private Policy policy(PolicyType type) {
        Policy p = new Policy();
        p.setId(UUID.randomUUID());
        p.setPolicyNumber("MOT-1001");
        p.setOwnerId(ALI);
        p.setType(type);
        p.setActive(true);
        p.setTeamId("motor-team");
        return p;
    }

    private Claim claim(ClaimStatus status, UUID assignee) {
        Claim c = new Claim();
        c.setId(UUID.randomUUID());
        c.setClaimNumber("CLM-1001");
        c.setClaimantId(ALI);
        c.setPolicyId(UUID.randomUUID());
        c.setTeamId("motor-team");
        c.setType(ClaimType.MOTOR);
        c.setStatus(status);
        c.setAssignedOfficerId(assignee);
        c.setReserveAmount(new BigDecimal("3000"));
        c.setDescription("Rear bumper damaged");
        c.setIncidentDate(LocalDate.now().minusDays(1));
        c.setIdempotencyKey("key-1");
        c.setCreatedAt(Instant.now());
        c.setVersion(0L);
        return c;
    }
}
