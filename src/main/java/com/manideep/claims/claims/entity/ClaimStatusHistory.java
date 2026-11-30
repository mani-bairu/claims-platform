package com.manideep.claims.claims.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "claim_status_history", indexes = @Index(name = "idx_history_claim", columnList = "claim_id"))
@Getter
@Setter
@NoArgsConstructor
public class ClaimStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private UUID claimId;

    @Enumerated(EnumType.STRING)
    private ClaimStatus fromStatus;      // null for the first entry

    @Enumerated(EnumType.STRING)
    private ClaimStatus toStatus;

    private UUID changedBy;

    @Column(columnDefinition = "TEXT")
    private String note;

    private Instant changedAt;
}
