package com.manideep.claims.policy;

import com.manideep.claims.policy.entity.Policy;
import com.manideep.claims.policy.entity.PolicyType;
import com.manideep.claims.policy.repository.PolicyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PolicySeeder implements ApplicationRunner {

    private static final UUID ALI_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");

    private final PolicyRepository policyRepository;

    @Override
    public void run(ApplicationArguments args) {
        if (policyRepository.count() > 0) {
            return;
        }
        create("aaaaaaaa-0000-0000-0000-000000000001", "MOT-1001", PolicyType.MOTOR, true, "motor-team");
        create("aaaaaaaa-0000-0000-0000-000000000002", "PRO-2001", PolicyType.PROPERTY, true, "property-team");
        create("aaaaaaaa-0000-0000-0000-000000000003", "MOT-1999", PolicyType.MOTOR, false, "motor-team");  // expired → test 422
    }

    private void create(String id, String number, PolicyType type, boolean active, String teamId) {
        Policy p = new Policy();
        p.setId(UUID.fromString(id));
        p.setPolicyNumber(number);
        p.setOwnerId(ALI_ID);
        p.setType(type);
        p.setActive(active);
        p.setTeamId(teamId);
        policyRepository.save(p);
    }
}
