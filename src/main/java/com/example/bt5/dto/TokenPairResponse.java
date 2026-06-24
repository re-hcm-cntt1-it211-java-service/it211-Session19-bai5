package com.example.bt5.dto;

import java.time.Instant;
import java.util.List;

public record TokenPairResponse(
        String message,
        String username,
        String deviceId,
        String accessToken,
        Instant accessTokenExpiresAt,
        String refreshToken,
        Instant refreshTokenExpiresAt,
        List<String> roles
) {
}
