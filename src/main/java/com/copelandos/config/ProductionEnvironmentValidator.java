package com.copelandos.config;

import com.copelandos.auth.service.PasswordPolicyService;
import com.copelandos.config.properties.CopelandOsProperties;
import org.springframework.core.env.Environment;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Production startup checks. Invoked by {@link ProductionConfigurationValidator} during context initialization.
 */
final class ProductionEnvironmentValidator {

    private static final int MIN_JWT_SECRET_BYTES = 32;

    private ProductionEnvironmentValidator() {
    }

    static void validate(
            Environment environment,
            CopelandOsProperties properties,
            PasswordPolicyService passwordPolicyService
    ) {
        requireProperty(environment, "spring.datasource.url", "DATABASE_URL");
        requireProperty(environment, "spring.datasource.username", "DATABASE_USERNAME");
        requireProperty(environment, "spring.datasource.password", "DATABASE_PASSWORD");

        String jwtSecret = properties.jwt().secret();
        if (!StringUtils.hasText(jwtSecret)) {
            throw new IllegalStateException("JWT_SECRET must be set in production");
        }
        if (jwtSecret.getBytes(StandardCharsets.UTF_8).length < MIN_JWT_SECRET_BYTES) {
            throw new IllegalStateException(
                    "JWT_SECRET must be at least " + MIN_JWT_SECRET_BYTES + " bytes for HMAC-SHA256"
            );
        }

        List<String> allowedOrigins = properties.security().cors().allowedOrigins();
        if (allowedOrigins.isEmpty()) {
            throw new IllegalStateException("CORS_ALLOWED_ORIGINS must be set in production");
        }
        assertNoWildcardOrigins(allowedOrigins);

        if (properties.owner().bootstrapEnabled()) {
            requireText(properties.owner().username(), "OWNER_USERNAME");
            requireText(properties.owner().email(), "OWNER_EMAIL");
            requireText(properties.owner().displayName(), "OWNER_DISPLAY_NAME");
            requireText(properties.owner().password(), "OWNER_PASSWORD");
            passwordPolicyService.assertValid(properties.owner().password());
        }
    }

    private static void assertNoWildcardOrigins(List<String> allowedOrigins) {
        for (String origin : allowedOrigins) {
            if (!StringUtils.hasText(origin)) {
                throw new IllegalStateException("CORS_ALLOWED_ORIGINS must not contain blank entries");
            }
            if ("*".equals(origin.trim()) || origin.contains("*")) {
                throw new IllegalStateException("CORS_ALLOWED_ORIGINS must not contain wildcards in production");
            }
        }
    }

    private static void requireProperty(Environment environment, String propertyKey, String envName) {
        if (!StringUtils.hasText(environment.getProperty(propertyKey))) {
            throw new IllegalStateException(envName + " must be set in production");
        }
    }

    private static void requireText(String value, String envName) {
        if (!StringUtils.hasText(value)) {
            throw new IllegalStateException(envName + " must be set when OWNER_BOOTSTRAP_ENABLED=true");
        }
    }
}
