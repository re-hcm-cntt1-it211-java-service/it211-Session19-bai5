package com.example.bt5.model;

import java.time.Instant;

public class RefreshSession {
    private final String sessionId;
    private final String username;
    private final String deviceId;
    private final Instant createdAt;
    private Instant expiresAt;
    private Instant lastUsedAt;
    private String refreshToken;
    private boolean revoked;

    public RefreshSession(String sessionId, String username, String deviceId, String refreshToken, Instant createdAt, Instant expiresAt) {
        this.sessionId = sessionId;
        this.username = username;
        this.deviceId = deviceId;
        this.refreshToken = refreshToken;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.lastUsedAt = createdAt;
    }

    public String getSessionId() {
        return sessionId;
    }

    public String getUsername() {
        return username;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public Instant getLastUsedAt() {
        return lastUsedAt;
    }

    public void setLastUsedAt(Instant lastUsedAt) {
        this.lastUsedAt = lastUsedAt;
    }

    public boolean isRevoked() {
        return revoked;
    }

    public void setRevoked(boolean revoked) {
        this.revoked = revoked;
    }

    public boolean isExpired(Instant now) {
        return !expiresAt.isAfter(now);
    }
}
