package com.example.bt5.repository;

import com.example.bt5.model.RefreshSession;
import java.util.List;
import java.util.Optional;

public interface RefreshSessionRepository {
    RefreshSession save(RefreshSession refreshSession);

    Optional<RefreshSession> findByRefreshToken(String refreshToken);

    List<RefreshSession> findByUsername(String username);

    void revokeAllByUsername(String username);
}
