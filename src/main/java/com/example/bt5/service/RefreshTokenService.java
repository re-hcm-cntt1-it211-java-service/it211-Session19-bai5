package com.example.bt5.service;

import com.example.bt5.exception.InvalidRefreshTokenException;
import com.example.bt5.exception.RevokedRefreshTokenException;
import com.example.bt5.model.RefreshSession;
import com.example.bt5.model.UserAccount;
import com.example.bt5.repository.RefreshSessionRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RefreshTokenService {
    private final RefreshSessionRepository refreshSessionRepository;
    private final JwtService jwtService;
    private final UserAccountService userAccountService;
    private final Clock clock;

    @Autowired
    public RefreshTokenService(RefreshSessionRepository refreshSessionRepository, JwtService jwtService, UserAccountService userAccountService) {
        this(refreshSessionRepository, jwtService, userAccountService, Clock.systemUTC());
    }

    RefreshTokenService(RefreshSessionRepository refreshSessionRepository, JwtService jwtService, UserAccountService userAccountService, Clock clock) {
        this.refreshSessionRepository = refreshSessionRepository;
        this.jwtService = jwtService;
        this.userAccountService = userAccountService;
        this.clock = clock;
    }

    public RefreshSession createSession(String username, String deviceId) {
        Instant now = clock.instant();
        String resolvedDeviceId = (deviceId == null || deviceId.isBlank()) ? UUID.randomUUID().toString() : deviceId;
        RefreshSession session = new RefreshSession(
                UUID.randomUUID().toString(),
                username,
                resolvedDeviceId,
                UUID.randomUUID().toString(),
                now,
                jwtService.calculateRefreshTokenExpiry(now)
        );
        return refreshSessionRepository.save(session);
    }

    public RefreshSession validateAndRotate(String refreshToken) {
        RefreshSession session = refreshSessionRepository.findByRefreshToken(refreshToken)
                .orElseThrow(() -> new InvalidRefreshTokenException("Refresh Token không tồn tại hoặc đã sai định dạng."));

        if (session.isRevoked()) {
            throw new RevokedRefreshTokenException("Refresh Token đã bị thu hồi trước đó.");
        }

        if (session.isExpired(clock.instant())) {
            session.setRevoked(true);
            throw new InvalidRefreshTokenException("Refresh Token đã hết hạn.");
        }

        UserAccount user = userAccountService.getByUsername(session.getUsername());
        if (!userAccountService.isTokenIssuedAfterRevocation(user, session.getCreatedAt())) {
            session.setRevoked(true);
            throw new RevokedRefreshTokenException("Refresh Token thuộc phiên đã bị thu hồi.");
        }

        session.setRefreshToken(UUID.randomUUID().toString());
        session.setLastUsedAt(clock.instant());
        session.setExpiresAt(jwtService.calculateRefreshTokenExpiry(clock.instant()));
        return refreshSessionRepository.save(session);
    }

    public void revokeAllForUser(String username) {
        refreshSessionRepository.revokeAllByUsername(username);
    }
}
