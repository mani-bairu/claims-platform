package com.manideep.claims.auth.service;

import com.manideep.claims.auth.dto.LoginRequest;
import com.manideep.claims.auth.dto.LoginResponse;
import com.manideep.claims.auth.entity.User;
import com.manideep.claims.auth.repository.UserRepository;
import com.manideep.claims.shared.security.JwtService;
import com.manideep.claims.shared.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmailIgnoreCase(request.email())
                .filter(u -> passwordEncoder.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(() -> new BadCredentialsException("Bad credentials"));   // same error for wrong email OR password

        UserPrincipal principal = new UserPrincipal(user.getId(), user.getEmail(), user.getRole(), user.getTeamId());
        String token = jwtService.createToken(principal);

        return new LoginResponse(token, user.getId(), user.getName(), user.getRole().name(), user.getTeamId());
    }
}
