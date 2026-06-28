package com.copelandos.config;

import com.copelandos.auth.service.PasswordPolicyService;
import com.copelandos.config.properties.CopelandOsProperties;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;

/**
 * Fails fast at startup when required production secrets or settings are missing.
 */
@Component
@Profile("prod")
public class ProductionConfigurationValidator {

    private static final int MIN_JWT_SECRET_BYTES = 32;

    public ProductionConfigurationValidator(
            CopelandOsProperties properties,
            Environment environment,
            PasswordPolicyService passwordPolicyService
    ) {
        validate(environment, properties, passwordPolicyService);
    }

    private void validate(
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

        if (properties.security().cors().allowedOrigins().isEmpty()) {
            throw new IllegalStateException("CORS_ALLOWED_ORIGINS must be set in production");
        }

        if (properties.owner().bootstrapEnabled()) {
            requireText(properties.owner().username(), "OWNER_USERNAME");
            requireText(properties.owner().email(), "OWNER_EMAIL");
            requireText(properties.owner().displayName(), "OWNER_DISPLAY_NAME");
            requireText(properties.owner().password(), "OWNER_INITIAL_PASSWORD");
            passwordPolicyService.assertValid(properties.owner().password());
        }
    }

    private void requireProperty(Environment environment, String propertyKey, String envName) {
        if (!StringUtils.hasText(environment.getProperty(propertyKey))) {
            throw new IllegalStateException(envName + " must be set in production");
        }
    }

    private void requireText(String value, String envName) {
        if (!StringUtils.hasText(value)) {
            throw new IllegalStateException(envName + " must be set when OWNER_BOOTSTRAP_ENABLED=true");
        }
    }
}
