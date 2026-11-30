package com.manideep.claims.auth;

import com.manideep.claims.auth.entity.User;
import com.manideep.claims.auth.repository.UserRepository;
import com.manideep.claims.shared.security.Role;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements ApplicationRunner {

    public static final UUID ALI_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.count() > 0) {
            return;                                       // already seeded
        }
        create(ALI_ID, "Ali", "ali@demo.com", Role.CLAIMANT, null);
        create(UUID.fromString("22222222-2222-2222-2222-222222222222"), "Sita", "sita@demo.com", Role.OFFICER, "motor-team");
        create(UUID.fromString("33333333-3333-3333-3333-333333333333"), "Ram", "ram@demo.com", Role.OFFICER, "motor-team");
        create(UUID.fromString("44444444-4444-4444-4444-444444444444"), "Mei", "mei@demo.com", Role.OFFICER, "property-team");
        create(UUID.fromString("55555555-5555-5555-5555-555555555555"), "Manager Tan", "tan@demo.com", Role.MANAGER, null);
        log.info("Seeded demo users (password: password123)");
    }

    private void create(UUID id, String name, String email, Role role, String teamId) {
        User user = new User();
        user.setId(id);
        user.setName(name);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode("password123"));
        user.setRole(role);
        user.setTeamId(teamId);
        userRepository.save(user);
    }
}
