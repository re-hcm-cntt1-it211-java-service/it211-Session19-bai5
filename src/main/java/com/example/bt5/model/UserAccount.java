package com.example.bt5.model;

import java.time.Instant;
import java.util.List;

public class UserAccount {
    private final String username;
    private final String password;
    private final List<String> roles;
    private Instant revokedAt;

    public UserAccount(String username, String password, List<String> roles) {
        this.username = username;
        this.password = password;
        this.roles = roles;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public List<String> getRoles() {
        return roles;
    }

    public Instant getRevokedAt() {
        return revokedAt;
    }

    public void setRevokedAt(Instant revokedAt) {
        this.revokedAt = revokedAt;
    }
}
