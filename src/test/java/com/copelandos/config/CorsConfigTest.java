package com.copelandos.config;

import com.copelandos.config.properties.CopelandOsProperties;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CorsConfigTest {

    private static final String PRODUCTION_ORIGIN = "https://copelandos.app";
    private static final String LOCAL_ORIGIN = "http://localhost:3000";

    @Test
    void configuresExactOriginsMethodsAndHeaders() {
        CorsConfigurationSource source = corsSource(PRODUCTION_ORIGIN + "," + LOCAL_ORIGIN);

        MockHttpServletRequest request = new MockHttpServletRequest("OPTIONS", "/api/auth/login");
        CorsConfiguration configuration = source.getCorsConfiguration(request);

        assertThat(configuration).isNotNull();
        assertThat(configuration.getAllowedOrigins()).containsExactly(PRODUCTION_ORIGIN, LOCAL_ORIGIN);
        assertThat(configuration.getAllowedMethods()).containsExactlyInAnyOrder(
                "GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"
        );
        assertThat(configuration.getAllowedHeaders()).containsExactly("Authorization", "Content-Type");
        assertThat(configuration.getAllowCredentials()).isTrue();
    }

    @Test
    void splitsCommaSeparatedOriginsFromSinglePropertyValue() {
        CorsConfigurationSource source = corsSource("https://copelandos.app,http://localhost:3000");

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/books");
        CorsConfiguration configuration = source.getCorsConfiguration(request);

        assertThat(configuration).isNotNull();
        assertThat(configuration.getAllowedOrigins()).containsExactly(
                "https://copelandos.app",
                "http://localhost:3000"
        );
        assertThat(configuration.getAllowedOrigins()).doesNotContain("*");
    }

    private static CorsConfigurationSource corsSource(String allowedOrigins) {
        CopelandOsProperties properties = new CopelandOsProperties(
                new CopelandOsProperties.JwtProperties("secret", 900, 604_800),
                new CopelandOsProperties.OwnerProperties(false, "", "", "", ""),
                new CopelandOsProperties.LockoutProperties(5, 15),
                new CopelandOsProperties.SecurityProperties(
                        new CopelandOsProperties.CorsProperties(
                                List.of(allowedOrigins),
                                List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"),
                                List.of("Authorization", "Content-Type"),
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
        return new CorsConfig(properties).corsConfigurationSource();
    }
}
