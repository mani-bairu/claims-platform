package com.manideep.claims.auth.entity;

import com.manideep.claims.shared.security.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {

    @Id
    private UUID id;

    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String passwordHash;      // BCrypt hash, never the plain password

    @Enumerated(EnumType.STRING)
    private Role role;

    private String teamId;            // officers only, e.g. "motor-team"
}
