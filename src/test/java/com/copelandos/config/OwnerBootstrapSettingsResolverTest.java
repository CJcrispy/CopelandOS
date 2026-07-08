package com.copelandos.config;

import com.copelandos.config.properties.CopelandOsProperties;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

import static org.assertj.core.api.Assertions.assertThat;

class OwnerBootstrapSettingsResolverTest {

    @Test
    void resolvesBootstrapSettingsFromEcsEnvironmentVariables() {
        MockEnvironment environment = new MockEnvironment()
                .withProperty("OWNER_BOOTSTRAP_ENABLED", "true")
                .withProperty("OWNER_USERNAME", "ecs-admin")
                .withProperty("OWNER_EMAIL", "admin@example.com")
                .withProperty("OWNER_DISPLAY_NAME", "ECS Admin")
                .withProperty("OWNER_PASSWORD", "BootstrapPass123!");

        CopelandOsProperties properties = emptyOwnerProperties();

        OwnerBootstrapSettingsResolver.ResolvedOwnerBootstrapSettings resolved =
                OwnerBootstrapSettingsResolver.resolve(environment, properties);

        assertThat(resolved.bootstrapEnabled()).isTrue();
        assertThat(resolved.username()).isEqualTo("ecs-admin");
        assertThat(resolved.email()).isEqualTo("admin@example.com");
        assertThat(resolved.displayName()).isEqualTo("ECS Admin");
        assertThat(resolved.password()).isEqualTo("BootstrapPass123!");
    }

    @Test
    void prefersEnvironmentVariablesOverBoundProperties() {
        MockEnvironment environment = new MockEnvironment()
                .withProperty("OWNER_BOOTSTRAP_ENABLED", "true")
                .withProperty("OWNER_USERNAME", "ecs-admin")
                .withProperty("OWNER_EMAIL", "admin@example.com")
                .withProperty("OWNER_DISPLAY_NAME", "ECS Admin")
                .withProperty("OWNER_PASSWORD", "BootstrapPass123!");

        CopelandOsProperties properties = new CopelandOsProperties(
                new CopelandOsProperties.JwtProperties("secret", 900, 604_800),
                new CopelandOsProperties.OwnerProperties(true, "bound-user", "bound@example.com", "Bound", "BoundPass123!"),
                new CopelandOsProperties.LockoutProperties(5, 15),
                minimalSecurityProperties()
        );

        OwnerBootstrapSettingsResolver.ResolvedOwnerBootstrapSettings resolved =
                OwnerBootstrapSettingsResolver.resolve(environment, properties);

        assertThat(resolved.username()).isEqualTo("ecs-admin");
        assertThat(resolved.password()).isEqualTo("BootstrapPass123!");
    }

    private static CopelandOsProperties emptyOwnerProperties() {
        return new CopelandOsProperties(
                new CopelandOsProperties.JwtProperties("secret", 900, 604_800),
                new CopelandOsProperties.OwnerProperties(true, "", "", "", ""),
                new CopelandOsProperties.LockoutProperties(5, 15),
                minimalSecurityProperties()
        );
    }

    private static CopelandOsProperties.SecurityProperties minimalSecurityProperties() {
        return new CopelandOsProperties.SecurityProperties(
                new CopelandOsProperties.CorsProperties(
                        java.util.List.of("https://app.example.com"),
                        java.util.List.of("GET"),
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
        );
    }
}
