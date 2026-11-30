package com.manideep.claims.policy.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "policies")
@Getter
@Setter
@NoArgsConstructor
public class Policy {

    @Id
    private UUID id;

    @Column(unique = true, nullable = false)
    private String policyNumber;     // e.g. MOT-1001

    @Column(nullable = false)
    private UUID ownerId;            // the claimant who owns it

    @Enumerated(EnumType.STRING)
    private PolicyType type;

    private boolean active;

    private String teamId;           // which officer team handles claims on this policy
}
