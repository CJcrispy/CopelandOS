package com.copelandos.auth.service;

import com.copelandos.auth.exception.LoginRateLimitExceededException;
import com.copelandos.config.properties.CopelandOsProperties;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory per-IP login rate limiting for brute-force protection.
 */
@Service
public class LoginRateLimitService {

    private final boolean enabled;
    private final int maxAttempts;
    private final long windowSeconds;
    private final Map<String, Deque<Instant>> attemptsByIp = new ConcurrentHashMap<>();

    public LoginRateLimitService(CopelandOsProperties copelandOsProperties) {
        var config = copelandOsProperties.security().loginRateLimit();
        this.enabled = config.enabled();
        this.maxAttempts = config.maxAttempts();
        this.windowSeconds = config.windowSeconds();
    }

    public void assertAllowed(String ipAddress) {
        if (!enabled || ipAddress == null || ipAddress.isBlank()) {
            return;
        }

        Instant now = Instant.now();
        Instant windowStart = now.minusSeconds(windowSeconds);
        Deque<Instant> attempts = attemptsByIp.computeIfAbsent(ipAddress, key -> new ArrayDeque<>());

        synchronized (attempts) {
            while (!attempts.isEmpty() && attempts.peekFirst().isBefore(windowStart)) {
                attempts.removeFirst();
            }
            if (attempts.size() >= maxAttempts) {
                throw new LoginRateLimitExceededException();
            }
            attempts.addLast(now);
        }
    }
}
