package com.copelandos.config;

import com.copelandos.auth.service.PasswordPolicyService;
import com.copelandos.config.properties.CopelandOsProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.env.MockEnvironment;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(MockitoExtension.class)
class ProductionEnvironmentValidatorTest {

    @Mock
    private PasswordPolicyService passwordPolicyService;

    private MockEnvironment environment;

    @BeforeEach
    void setUp() {
        environment = new MockEnvironment()
                .withProperty("spring.datasource.url", "jdbc:postgresql://localhost:5432/copelandos")
                .withProperty("spring.datasource.username", "dbuser")
                .withProperty("spring.datasource.password", "dbpass");
    }

    @Test
    void failsWhenJwtSecretMissing() {
        CopelandOsProperties properties = productionProperties("", "https://app.example.com", false);

        assertThatThrownBy(() -> ProductionEnvironmentValidator.validate(environment, properties, passwordPolicyService))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("JWT_SECRET must be set in production");
    }

    @Test
    void failsWhenJwtSecretTooShort() {
        CopelandOsProperties properties = productionProperties("short", "https://app.example.com", false);

        assertThatThrownBy(() -> ProductionEnvironmentValidator.validate(environment, properties, passwordPolicyService))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("JWT_SECRET must be at least 32 bytes");
    }

    @Test
    void failsWhenCorsOriginsMissing() {
        CopelandOsProperties properties = productionProperties(validJwtSecret(), "", false);

        assertThatThrownBy(() -> ProductionEnvironmentValidator.validate(environment, properties, passwordPolicyService))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("CORS_ALLOWED_ORIGINS must be set in production");
    }

    @Test
    void failsWhenCorsWildcardUsed() {
        CopelandOsProperties properties = productionProperties(validJwtSecret(), "*", false);

        assertThatThrownBy(() -> ProductionEnvironmentValidator.validate(environment, properties, passwordPolicyService))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("CORS_ALLOWED_ORIGINS must not contain wildcards in production");
    }

    @Test
    void failsWhenBootstrapEnabledWithoutOwnerPassword() {
        CopelandOsProperties properties = productionProperties(
                validJwtSecret(),
                "https://app.example.com",
                true
        );

        assertThatThrownBy(() -> ProductionEnvironmentValidator.validate(environment, properties, passwordPolicyService))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("OWNER_PASSWORD must be set when OWNER_BOOTSTRAP_ENABLED=true");
    }

    @Test
    void passesWithValidProductionConfiguration() {
        CopelandOsProperties properties = productionProperties(
                validJwtSecret(),
                "https://app.example.com",
                false
        );

        ProductionEnvironmentValidator.validate(environment, properties, passwordPolicyService);
    }

    private static String validJwtSecret() {
        return "prod-test-jwt-secret-at-least-32-bytes-long";
    }

    private static CopelandOsProperties productionProperties(
            String jwtSecret,
            String corsOrigins,
            boolean bootstrapEnabled
    ) {
        return new CopelandOsProperties(
                new CopelandOsProperties.JwtProperties(jwtSecret, 900, 604_800),
                new CopelandOsProperties.OwnerProperties(
                        bootstrapEnabled,
                        bootstrapEnabled ? "owner" : "",
                        bootstrapEnabled ? "owner@example.com" : "",
                        bootstrapEnabled ? "Owner" : "",
                        ""
                ),
                new CopelandOsProperties.LockoutProperties(5, 15),
                new CopelandOsProperties.SecurityProperties(
                        new CopelandOsProperties.CorsProperties(
                                corsOrigins.isBlank() ? java.util.List.of() : java.util.List.of(corsOrigins),
                                java.util.List.of("GET", "POST"),
                                java.util.List.of("*"),
                                true
                        ),
                        new CopelandOsProperties.LoginRateLimitProperties(true, 20, 60),
                        new CopelandOsProperties.SecurityHeadersProperties(
                                "default-src 'self'",
                                true,
                                true,
                                "strict-origin-when-cross-origin",
                                "camera=()",
                                true,
                                31_536_000,
                                true
                        ),
                        new CopelandOsProperties.PasswordPolicyProperties(12, true, true, true, true)
                )
        );
    }
}
