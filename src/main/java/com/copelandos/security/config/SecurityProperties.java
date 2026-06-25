package com.copelandos.security.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "copelandos")
public record SecurityProperties(
        Jwt jwt,
        Owner owner,
        Lockout lockout
) {

    public record Jwt(
            String secret,
            long expirationSeconds
    ) {
    }

    public record Owner(
            boolean bootstrapEnabled,
            String username,
            String email,
            String displayName,
            String password
    ) {
    }

    public record Lockout(
            int maxFailedAttempts,
            long lockoutDurationMinutes
    ) {
    }
}
