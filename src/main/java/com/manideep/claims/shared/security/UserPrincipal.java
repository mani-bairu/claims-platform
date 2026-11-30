package com.manideep.claims.shared.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;
import java.util.UUID;

public record UserPrincipal(UUID id, String email, Role role, String teamId) {

    // Spring Security checks roles as "ROLE_XXX"
    public List<GrantedAuthority> authorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }
}