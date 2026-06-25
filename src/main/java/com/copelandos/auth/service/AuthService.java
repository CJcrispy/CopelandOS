package com.copelandos.auth.service;

import com.copelandos.auth.dto.ChangePasswordRequest;
import com.copelandos.auth.dto.LoginRequest;
import com.copelandos.auth.dto.LoginResponse;
import com.copelandos.auth.exception.InvalidCredentialsException;
import com.copelandos.common.audit.AuditService;
import com.copelandos.security.JwtService;
import com.copelandos.security.UserPrincipal;
import com.copelandos.users.entity.User;
import com.copelandos.users.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handles credential validation, JWT issuance, and password lifecycle events.
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AccountLockoutService accountLockoutService;
    private final AuditService auditService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AccountLockoutService accountLockoutService,
            AuditService auditService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.accountLockoutService = accountLockoutService;
        this.auditService = auditService;
    }

    @Transactional
    public LoginResponse login(LoginRequest request, HttpServletRequest httpRequest) {
        String ip = resolveClientIp(httpRequest);
        User user = userRepository.findByUsernameWithRolesAndPermissions(request.username()).orElse(null);

        if (user == null || !user.isEnabled()) {
            auditService.loginFailure(request.username(), ip, "Unknown or disabled user");
            throw new InvalidCredentialsException();
        }

        accountLockoutService.assertNotLocked(user);

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            accountLockoutService.recordFailedAttempt(user);
            auditService.loginFailure(user.getUsername(), ip, "Invalid password");
            throw new InvalidCredentialsException();
        }

        accountLockoutService.resetFailedAttempts(user);
        UserPrincipal principal = UserPrincipal.from(user);
        String accessToken = jwtService.generateAccessToken(principal);
        auditService.loginSuccess(user.getId(), user.getUsername(), ip);

        return LoginResponse.bearer(accessToken, jwtService.expirationSeconds());
    }

    @Transactional
    public void changePassword(UserPrincipal principal, ChangePasswordRequest request) {
        User user = userRepository.findById(principal.getId())
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }
        if (passwordEncoder.matches(request.newPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("New password must differ from current password");
        }

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        user.setMustChangePassword(false);
        userRepository.save(user);
        auditService.passwordReset(principal.getId(), user.getId(), user.getUsername());
    }

    private String resolveClientIp(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
