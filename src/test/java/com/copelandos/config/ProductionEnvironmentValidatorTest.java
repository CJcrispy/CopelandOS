package com.copelandos.config;

import com.copelandos.auth.service.PasswordPolicyService;
import com.copelandos.config.properties.CopelandOsProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.SpringApplication;
import org.springframework.mock.env.MockEnvironment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(MockitoExtension.class)
class ProductionEnvironmentValidatorTest {

    private static final String BOOTSTRAP_PASSWORD = "BootstrapPass123!";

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
        CopelandOsProperties properties = withOwner(
                productionProperties(validJwtSecret(), "https://app.example.com", true),
                true,
                "owner",
                "owner@example.com",
                "Owner",
                ""
        );

        assertThatThrownBy(() -> ProductionEnvironmentValidator.validate(environment, properties, passwordPolicyService))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("OWNER_PASSWORD must be set when OWNER_BOOTSTRAP_ENABLED=true");
    }

    @Test
    void failsWhenBootstrapEnabledWithoutOwnerUsernameFromEnvironmentOrProperties() {
        environment.setProperty("OWNER_BOOTSTRAP_ENABLED", "true");
        environment.setProperty("OWNER_EMAIL", "owner@example.com");
        environment.setProperty("OWNER_DISPLAY_NAME", "Owner");
        environment.setProperty("OWNER_PASSWORD", BOOTSTRAP_PASSWORD);

        CopelandOsProperties properties = withOwner(
                productionProperties(validJwtSecret(), "https://app.example.com", true),
                true,
                "",
                "",
                "",
                ""
        );

        assertThatThrownBy(() -> ProductionEnvironmentValidator.validate(environment, properties, passwordPolicyService))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("OWNER_USERNAME must be set when OWNER_BOOTSTRAP_ENABLED=true");
    }

    @Test
    void failsWhenBootstrapEnabledWithoutOwnerPasswordFromEnvironmentOrProperties() {
        environment.setProperty("OWNER_BOOTSTRAP_ENABLED", "true");
        environment.setProperty("OWNER_USERNAME", "ecs-admin");
        environment.setProperty("OWNER_EMAIL", "owner@example.com");
        environment.setProperty("OWNER_DISPLAY_NAME", "Owner");

        CopelandOsProperties properties = withOwner(
                productionProperties(validJwtSecret(), "https://app.example.com", true),
                true,
                "",
                "",
                "",
                ""
        );

        assertThatThrownBy(() -> ProductionEnvironmentValidator.validate(environment, properties, passwordPolicyService))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("OWNER_PASSWORD must be set when OWNER_BOOTSTRAP_ENABLED=true");
    }

    @Test
    void passesWhenBootstrapEnabledWithOwnerCredentialsFromEnvironmentVariables() {
        environment.setProperty("OWNER_BOOTSTRAP_ENABLED", "true");
        environment.setProperty("OWNER_USERNAME", "ecs-admin");
        environment.setProperty("OWNER_EMAIL", "owner@example.com");
        environment.setProperty("OWNER_DISPLAY_NAME", "Owner");
        environment.setProperty("OWNER_PASSWORD", BOOTSTRAP_PASSWORD);

        CopelandOsProperties properties = withOwner(
                productionProperties(validJwtSecret(), "https://app.example.com", true),
                true,
                "",
                "",
                "",
                ""
        );

        ProductionEnvironmentValidator.validate(environment, properties, passwordPolicyService);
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

    @Test
    void environmentPostProcessorBridgesOwnerEnvironmentVariables() {
        MockEnvironment bridgedEnvironment = new MockEnvironment()
                .withProperty("OWNER_BOOTSTRAP_ENABLED", "true")
                .withProperty("OWNER_USERNAME", "ecs-admin")
                .withProperty("OWNER_PASSWORD", BOOTSTRAP_PASSWORD);

        new OwnerBootstrapEnvironmentPostProcessor().postProcessEnvironment(bridgedEnvironment, new SpringApplication());

        assertThat(bridgedEnvironment.getProperty("copelandos.owner.bootstrap-enabled")).isEqualTo("true");
        assertThat(bridgedEnvironment.getProperty("copelandos.owner.username")).isEqualTo("ecs-admin");
        assertThat(bridgedEnvironment.getProperty("copelandos.owner.password")).isEqualTo(BOOTSTRAP_PASSWORD);
    }

    private static String validJwtSecret() {
        return "prod-test-jwt-secret-at-least-32-bytes-long";
    }

    private static CopelandOsProperties productionProperties(
            String jwtSecret,
            String corsOrigins,
            boolean bootstrapEnabled
    ) {
        return withOwner(
                new CopelandOsProperties(
                        new CopelandOsProperties.JwtProperties(jwtSecret, 900, 604_800),
                        new CopelandOsProperties.OwnerProperties(false, "", "", "", ""),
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
                ),
                bootstrapEnabled,
                bootstrapEnabled ? "owner" : "",
                bootstrapEnabled ? "owner@example.com" : "",
                bootstrapEnabled ? "Owner" : "",
                bootstrapEnabled ? BOOTSTRAP_PASSWORD : ""
        );
    }

    private static CopelandOsProperties withOwner(
            CopelandOsProperties properties,
            boolean bootstrapEnabled,
            String username,
            String email,
            String displayName,
            String password
    ) {
        return new CopelandOsProperties(
                properties.jwt(),
                new CopelandOsProperties.OwnerProperties(
                        bootstrapEnabled,
                        username,
                        email,
                        displayName,
                        password
                ),
                properties.lockout(),
                properties.security()
        );
    }
}
