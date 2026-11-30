package com.manideep.claims.auth.controller;

import com.manideep.claims.auth.dto.LoginRequest;
import com.manideep.claims.auth.dto.LoginResponse;
import com.manideep.claims.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}