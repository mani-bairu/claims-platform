package com.manideep.claims.claims.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "claims",
        uniqueConstraints = @UniqueConstraint(name = "uq_claim_idempotency",
                columnNames = {"claimant_id", "idempotency_key"}),          // double-click protection
        indexes = @Index(name = "idx_claims_queue", columnList = "team_id, status, created_at"))  // fast officer queue
@Getter
@Setter
@NoArgsConstructor
public class Claim {

    @Id
    private UUID id;

    @Column(unique = true, nullable = false)
    private String claimNumber;          // CLM-1000

    @Column(nullable = false)
    private UUID claimantId;

    @Column(nullable = false)
    private UUID policyId;

    @Column(nullable = false)
    private String teamId;

    @Enumerated(EnumType.STRING)
    private ClaimType type;

    @Enumerated(EnumType.STRING)
    private ClaimStatus status;

    private UUID assignedOfficerId;

    @Column(precision = 14, scale = 2, nullable = false)
    private BigDecimal reserveAmount;    // estimated payout → exposure

    @Column(precision = 14, scale = 2)
    private BigDecimal settledAmount;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String description;

    private LocalDate incidentDate;

    @Column(nullable = false)
    private String idempotencyKey;

    private Instant createdAt;

    // Optimistic locking: UPDATE ... WHERE version = ?
    // Long (not long): null = new entity → Spring Data uses persist()
    @Version
    private Long version;
}
