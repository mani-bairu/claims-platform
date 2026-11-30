package com.manideep.claims.policy.service;

import com.manideep.claims.policy.entity.Policy;
import com.manideep.claims.policy.repository.PolicyRepository;
import com.manideep.claims.shared.web.InvalidPolicyException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PolicyService {

    private final PolicyRepository policyRepository;

    // The policy must exist, belong to this claimant, and be active. Otherwise 422.
    @Transactional(readOnly = true)
    public Policy requireActivePolicy(String policyNumber, UUID claimantId) {
        Policy policy = policyRepository.findByPolicyNumberAndOwnerId(policyNumber, claimantId)
                .orElseThrow(() -> new InvalidPolicyException("No policy " + policyNumber + " found for you"));
        if (!policy.isActive()) {
            throw new InvalidPolicyException("Policy " + policyNumber + " is not active");
        }
        return policy;
    }
}
