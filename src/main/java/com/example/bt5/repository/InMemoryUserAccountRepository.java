package com.example.bt5.repository;

import com.example.bt5.model.UserAccount;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryUserAccountRepository implements UserAccountRepository {
    private final ConcurrentHashMap<String, UserAccount> users = new ConcurrentHashMap<>();

    @Override
    public Optional<UserAccount> findByUsername(String username) {
        return Optional.ofNullable(users.get(username));
    }

    @Override
    public UserAccount save(UserAccount userAccount) {
        users.put(userAccount.getUsername(), userAccount);
        return userAccount;
    }
}
