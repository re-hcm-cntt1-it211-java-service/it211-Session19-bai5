package com.example.bt5.dto;

import java.time.Instant;

public record RevokeResponse(
        String message,
        String username,
        Instant revokedAt
) {
}
