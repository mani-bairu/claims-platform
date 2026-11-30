package com.manideep.claims.claims.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "claim_number_seq")
@Getter
@NoArgsConstructor
public class ClaimNumberSeq {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;          // 1, 2, 3... unique even under concurrent requests
}
