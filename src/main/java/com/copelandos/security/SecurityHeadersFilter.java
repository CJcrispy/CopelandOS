package com.copelandos.security;

import com.copelandos.config.properties.CopelandOsProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Adds security response headers configured via {@link CopelandOsProperties}.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class SecurityHeadersFilter extends OncePerRequestFilter {

    private final CopelandOsProperties.SecurityHeadersProperties headers;

    public SecurityHeadersFilter(CopelandOsProperties copelandOsProperties) {
        this.headers = copelandOsProperties.security().headers();
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        if (headers.contentSecurityPolicy() != null && !headers.contentSecurityPolicy().isBlank()) {
            response.setHeader("Content-Security-Policy", headers.contentSecurityPolicy());
        }
        if (headers.frameOptionsDeny()) {
            response.setHeader("X-Frame-Options", "DENY");
        }
        if (headers.contentTypeOptions()) {
            response.setHeader("X-Content-Type-Options", "nosniff");
        }
        if (headers.referrerPolicy() != null && !headers.referrerPolicy().isBlank()) {
            response.setHeader("Referrer-Policy", headers.referrerPolicy());
        }
        if (headers.permissionsPolicy() != null && !headers.permissionsPolicy().isBlank()) {
            response.setHeader("Permissions-Policy", headers.permissionsPolicy());
        }
        if (headers.hstsEnabled()) {
            String hsts = "max-age=" + headers.hstsMaxAgeSeconds();
            if (headers.hstsIncludeSubDomains()) {
                hsts += "; includeSubDomains";
            }
            response.setHeader("Strict-Transport-Security", hsts);
        }

        filterChain.doFilter(request, response);
    }
}
