package com.example.bt5.controller;

import com.example.bt5.dto.LoginRequest;
import com.example.bt5.dto.RefreshRequest;
import com.example.bt5.dto.RevokeResponse;
import com.example.bt5.dto.TokenPairResponse;
import com.example.bt5.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @ResponseStatus(HttpStatus.CREATED)
    public TokenPairResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request.username(), request.password(), request.deviceId());
    }

    @PostMapping("/refresh")
    public TokenPairResponse refresh(@Valid @RequestBody RefreshRequest request) {
        return authService.refresh(request.refreshToken());
    }

    @PostMapping("/revoke-all")
    public RevokeResponse revokeAll(Authentication authentication) {
        return authService.revokeAllForCurrentUser(authentication.getName());
    }
}
