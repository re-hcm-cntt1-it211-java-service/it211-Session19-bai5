package com.example.bt5.repository;

import com.example.bt5.model.UserAccount;
import java.util.Optional;

public interface UserAccountRepository {
    Optional<UserAccount> findByUsername(String username);

    UserAccount save(UserAccount userAccount);
}
