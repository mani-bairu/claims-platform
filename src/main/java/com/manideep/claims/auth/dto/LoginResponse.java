package com.manideep.claims.auth.dto;

import java.util.UUID;

public record LoginResponse(String token, UUID userId, String name, String role, String teamId) {
}
