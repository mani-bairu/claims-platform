package com.manideep.claims.policy.repository;

import com.manideep.claims.policy.entity.Policy;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PolicyRepository extends JpaRepository<Policy, UUID> {
    Optional<Policy> findByPolicyNumberAndOwnerId(String policyNumber, UUID ownerId);
}
