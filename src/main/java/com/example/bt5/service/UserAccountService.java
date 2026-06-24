package com.example.bt5.service;

import com.example.bt5.exception.InvalidCredentialsException;
import com.example.bt5.model.UserAccount;
import com.example.bt5.repository.UserAccountRepository;
import java.time.Clock;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserAccountService {
    private final UserAccountRepository userAccountRepository;
    private final Clock clock;

    @Autowired
    public UserAccountService(UserAccountRepository userAccountRepository) {
        this(userAccountRepository, Clock.systemUTC());
    }

    UserAccountService(UserAccountRepository userAccountRepository, Clock clock) {
        this.userAccountRepository = userAccountRepository;
        this.clock = clock;
        seedUsers();
    }

    public UserAccount authenticate(String username, String password) {
        UserAccount user = getByUsername(username);
        if (!user.getPassword().equals(password)) {
            throw new InvalidCredentialsException("Sai tên đăng nhập hoặc mật khẩu.");
        }
        return user;
    }

    public UserAccount getByUsername(String username) {
        return userAccountRepository.findByUsername(username)
                .orElseThrow(() -> new InvalidCredentialsException("Tài khoản không tồn tại."));
    }

    public void revokeAllSessions(String username) {
        UserAccount user = getByUsername(username);
        user.setRevokedAt(clock.instant());
        userAccountRepository.save(user);
    }

    public boolean isTokenIssuedAfterRevocation(UserAccount user, java.time.Instant issuedAt) {
        return user.getRevokedAt() == null || issuedAt.isAfter(user.getRevokedAt());
    }

    private void seedUsers() {
        userAccountRepository.save(new UserAccount("admin", "admin123", List.of("ROLE_ADMIN", "ROLE_USER")));
        userAccountRepository.save(new UserAccount("employee", "employee123", List.of("ROLE_USER")));
    }
}
