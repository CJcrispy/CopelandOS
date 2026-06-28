package com.copelandos.auth.service;

import com.copelandos.auth.exception.AccountLockedException;
import com.copelandos.config.properties.CopelandOsProperties;
import com.copelandos.users.entity.User;
import com.copelandos.users.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class AccountLockoutService {

    private final UserRepository userRepository;
    private final CopelandOsProperties copelandOsProperties;

    public AccountLockoutService(UserRepository userRepository, CopelandOsProperties copelandOsProperties) {
        this.userRepository = userRepository;
        this.copelandOsProperties = copelandOsProperties;
    }

    @Transactional(readOnly = true)
    public void assertNotLocked(User user) {
        if (user.isAccountLocked()) {
            throw new AccountLockedException("Account is locked until " + user.getLockedUntil());
        }
    }

    @Transactional
    public void recordFailedAttempt(User user) {
        user.incrementFailedLoginAttempts();
        if (user.getFailedLoginAttempts() >= copelandOsProperties.lockout().maxFailedAttempts()) {
            user.setLockedUntil(Instant.now().plus(
                    copelandOsProperties.lockout().lockoutDurationMinutes(),
                    ChronoUnit.MINUTES
            ));
        }
        userRepository.save(user);
    }

    @Transactional
    public void resetFailedAttempts(User user) {
        user.resetFailedLoginAttempts();
        userRepository.save(user);
    }
}
