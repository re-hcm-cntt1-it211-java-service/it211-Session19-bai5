package com.example.bt5.service;

import com.example.bt5.dto.RevokeResponse;
import com.example.bt5.dto.TokenPairResponse;
import com.example.bt5.model.RefreshSession;
import com.example.bt5.model.UserAccount;
import java.time.Instant;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserAccountService userAccountService;
    private final RefreshTokenService refreshTokenService;
    private final JwtService jwtService;

    public AuthService(UserAccountService userAccountService, RefreshTokenService refreshTokenService, JwtService jwtService) {
        this.userAccountService = userAccountService;
        this.refreshTokenService = refreshTokenService;
        this.jwtService = jwtService;
    }

    public TokenPairResponse login(String username, String password, String deviceId) {
        UserAccount user = userAccountService.authenticate(username, password);
        RefreshSession session = refreshTokenService.createSession(user.getUsername(), deviceId);
        Instant issuedAt = Instant.now();
        String accessToken = jwtService.generateAccessToken(user.getUsername(), user.getRoles(), session.getSessionId());

        return new TokenPairResponse(
                "Đăng nhập thành công.",
                user.getUsername(),
                session.getDeviceId(),
                accessToken,
                jwtService.calculateAccessTokenExpiry(issuedAt),
                session.getRefreshToken(),
                session.getExpiresAt(),
                user.getRoles()
        );
    }

    public TokenPairResponse refresh(String refreshToken) {
        RefreshSession session = refreshTokenService.validateAndRotate(refreshToken);
        UserAccount user = userAccountService.getByUsername(session.getUsername());
        Instant issuedAt = Instant.now();
        String accessToken = jwtService.generateAccessToken(user.getUsername(), user.getRoles(), session.getSessionId());

        return new TokenPairResponse(
                "Làm mới Access Token thành công.",
                user.getUsername(),
                session.getDeviceId(),
                accessToken,
                jwtService.calculateAccessTokenExpiry(issuedAt),
                session.getRefreshToken(),
                session.getExpiresAt(),
                user.getRoles()
        );
    }

    public RevokeResponse revokeAllForCurrentUser(String username) {
        userAccountService.revokeAllSessions(username);
        refreshTokenService.revokeAllForUser(username);
        return new RevokeResponse("Đã thu hồi toàn bộ phiên làm việc của chính bạn.", username, userAccountService.getByUsername(username).getRevokedAt());
    }

    public RevokeResponse revokeAllForTargetUser(String username) {
        userAccountService.revokeAllSessions(username);
        refreshTokenService.revokeAllForUser(username);
        return new RevokeResponse("Admin đã kích hoạt panic button và thu hồi toàn bộ phiên.", username, userAccountService.getByUsername(username).getRevokedAt());
    }
}
