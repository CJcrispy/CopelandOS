package com.copelandos.auth.service;

import com.copelandos.auth.dto.ChangePasswordRequest;
import com.copelandos.auth.dto.LoginRequest;
import com.copelandos.auth.dto.LoginResponse;
import com.copelandos.auth.dto.RefreshTokenRequest;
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
 * Handles credential validation, JWT issuance, refresh rotation, and password lifecycle events.
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final AccountLockoutService accountLockoutService;
    private final LoginRateLimitService loginRateLimitService;
    private final PasswordPolicyService passwordPolicyService;
    private final AuditService auditService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            RefreshTokenService refreshTokenService,
            AccountLockoutService accountLockoutService,
            LoginRateLimitService loginRateLimitService,
            PasswordPolicyService passwordPolicyService,
            AuditService auditService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.accountLockoutService = accountLockoutService;
        this.loginRateLimitService = loginRateLimitService;
        this.passwordPolicyService = passwordPolicyService;
        this.auditService = auditService;
    }

    @Transactional
    public LoginResponse login(LoginRequest request, HttpServletRequest httpRequest) {
        String ip = resolveClientIp(httpRequest);
        loginRateLimitService.assertAllowed(ip);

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
        return issueTokens(user, ip);
    }

    @Transactional
    public LoginResponse refresh(RefreshTokenRequest request) {
        User user = refreshTokenService.validateAndRotate(request.refreshToken());
        UserPrincipal principal = UserPrincipal.from(user);
        String accessToken = jwtService.generateAccessToken(principal);
        RefreshTokenService.IssuedRefreshToken refresh = refreshTokenService.issueRefreshToken(user);
        return LoginResponse.bearer(
                accessToken,
                jwtService.accessTokenExpirationSeconds(),
                refresh.token(),
                refresh.expiresInSeconds()
        );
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

        passwordPolicyService.assertValid(request.newPassword());
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        user.setMustChangePassword(false);
        invalidateUserTokens(user);
        userRepository.save(user);
        auditService.passwordChanged(principal.getId(), user.getId(), user.getUsername(), true);
    }

    private LoginResponse issueTokens(User user, String ip) {
        UserPrincipal principal = UserPrincipal.from(user);
        String accessToken = jwtService.generateAccessToken(principal);
        RefreshTokenService.IssuedRefreshToken refresh = refreshTokenService.issueRefreshToken(user);
        auditService.loginSuccess(user.getId(), user.getUsername(), ip);
        return LoginResponse.bearer(
                accessToken,
                jwtService.accessTokenExpirationSeconds(),
                refresh.token(),
                refresh.expiresInSeconds()
        );
    }

    private void invalidateUserTokens(User user) {
        user.setTokenVersion(user.getTokenVersion() + 1);
        refreshTokenService.revokeAllForUser(user.getId());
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
