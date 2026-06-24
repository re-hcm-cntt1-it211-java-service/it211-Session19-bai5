package com.example.bt5.repository;

import com.example.bt5.model.RefreshSession;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryRefreshSessionRepository implements RefreshSessionRepository {
    private final ConcurrentHashMap<String, RefreshSession> sessionsById = new ConcurrentHashMap<>();

    @Override
    public RefreshSession save(RefreshSession refreshSession) {
        sessionsById.put(refreshSession.getSessionId(), refreshSession);
        return refreshSession;
    }

    @Override
    public Optional<RefreshSession> findByRefreshToken(String refreshToken) {
        return sessionsById.values().stream()
                .filter(session -> session.getRefreshToken().equals(refreshToken))
                .findFirst();
    }

    @Override
    public List<RefreshSession> findByUsername(String username) {
        return sessionsById.values().stream()
                .filter(session -> session.getUsername().equals(username))
                .toList();
    }

    @Override
    public void revokeAllByUsername(String username) {
        sessionsById.values().stream()
                .filter(session -> session.getUsername().equals(username))
                .forEach(session -> session.setRevoked(true));
    }
}
