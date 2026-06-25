package com.copelandos.security;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/**
 * IAM-style permission checks for use with {@code @PreAuthorize("@authz.hasPermission(...)")}.
 */
@Component("authz")
public class AuthorizationService {

    public boolean hasPermission(Authentication authentication, String permission) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof UserPrincipal userPrincipal) {
            return userPrincipal.hasPermission(permission);
        }
        return false;
    }

    public boolean hasRole(Authentication authentication, String role) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof UserPrincipal userPrincipal) {
            return userPrincipal.hasRole(role);
        }
        return false;
    }
}
