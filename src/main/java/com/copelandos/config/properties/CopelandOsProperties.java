package com.copelandos.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Arrays;
import java.util.List;

/**
 * Root configuration for CopelandOS. Bound from {@code copelandos.*} in application profiles.
 */
@ConfigurationProperties(prefix = "copelandos")
public record CopelandOsProperties(
        JwtProperties jwt,
        OwnerProperties owner,
        LockoutProperties lockout,
        SecurityProperties security
) {

    public record JwtProperties(
            String secret,
            long accessTokenExpirationSeconds,
            long refreshTokenExpirationSeconds
    ) {
    }

    public record OwnerProperties(
            boolean bootstrapEnabled,
            String username,
            String email,
            String displayName,
            String password
    ) {
    }

    public record LockoutProperties(
            int maxFailedAttempts,
            long lockoutDurationMinutes
    ) {
    }

    public record SecurityProperties(
            CorsProperties cors,
            LoginRateLimitProperties loginRateLimit,
            SecurityHeadersProperties headers,
            PasswordPolicyProperties passwordPolicy
    ) {
    }

    public record CorsProperties(
            List<String> allowedOrigins,
            List<String> allowedMethods,
            List<String> allowedHeaders,
            boolean allowCredentials
    ) {
        public CorsProperties {
            allowedOrigins = normalizeList(allowedOrigins);
            allowedMethods = allowedMethods == null ? List.of() : List.copyOf(allowedMethods);
            allowedHeaders = allowedHeaders == null ? List.of() : List.copyOf(allowedHeaders);
        }

        private static List<String> normalizeList(List<String> values) {
            if (values == null || values.isEmpty()) {
                return List.of();
            }
            if (values.size() == 1 && values.get(0).contains(",")) {
                return Arrays.stream(values.get(0).split(","))
                        .map(String::trim)
                        .filter(value -> !value.isEmpty())
                        .toList();
            }
            return List.copyOf(values);
        }
    }

    public record LoginRateLimitProperties(
            boolean enabled,
            int maxAttempts,
            long windowSeconds
    ) {
    }

    public record SecurityHeadersProperties(
            String contentSecurityPolicy,
            boolean frameOptionsDeny,
            boolean contentTypeOptions,
            String referrerPolicy,
            String permissionsPolicy,
            boolean hstsEnabled,
            long hstsMaxAgeSeconds,
            boolean hstsIncludeSubDomains
    ) {
    }

    public record PasswordPolicyProperties(
            int minLength,
            boolean requireUppercase,
            boolean requireLowercase,
            boolean requireDigit,
            boolean requireSpecialCharacter
    ) {
    }
}
