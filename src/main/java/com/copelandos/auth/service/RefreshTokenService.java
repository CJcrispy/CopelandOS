package com.copelandos.auth.service;

import com.copelandos.auth.entity.RefreshToken;
import com.copelandos.auth.exception.InvalidTokenException;
import com.copelandos.auth.repository.RefreshTokenRepository;
import com.copelandos.config.properties.CopelandOsProperties;
import com.copelandos.users.entity.User;
import com.copelandos.users.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class RefreshTokenService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final long refreshTokenExpirationSeconds;

    public RefreshTokenService(
            RefreshTokenRepository refreshTokenRepository,
            UserRepository userRepository,
            CopelandOsProperties copelandOsProperties
    ) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.userRepository = userRepository;
        this.refreshTokenExpirationSeconds = copelandOsProperties.jwt().refreshTokenExpirationSeconds();
    }

    @Transactional
    public IssuedRefreshToken issueRefreshToken(User user) {
        String rawToken = generateRawToken();
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setTokenHash(hashToken(rawToken));
        refreshToken.setExpiresAt(Instant.now().plusSeconds(refreshTokenExpirationSeconds));
        refreshTokenRepository.save(refreshToken);
        return new IssuedRefreshToken(rawToken, refreshTokenExpirationSeconds);
    }

    @Transactional
    public User validateAndRotate(String rawToken) {
        RefreshToken existing = refreshTokenRepository
                .findByTokenHashAndRevokedFalse(hashToken(rawToken))
                .orElseThrow(() -> new InvalidTokenException("Invalid or expired refresh token"));

        if (existing.getExpiresAt().isBefore(Instant.now())) {
            existing.setRevoked(true);
            refreshTokenRepository.save(existing);
            throw new InvalidTokenException("Invalid or expired refresh token");
        }

        existing.setRevoked(true);
        refreshTokenRepository.save(existing);

        User user = userRepository.findByIdWithRolesAndPermissions(existing.getUser().getId())
                .orElseThrow(() -> new InvalidTokenException("Invalid or expired refresh token"));

        if (!user.isEnabled() || user.isAccountLocked()) {
            throw new InvalidTokenException("Invalid or expired refresh token");
        }

        return user;
    }

    @Transactional
    public void revokeAllForUser(UUID userId) {
        refreshTokenRepository.revokeAllActiveForUser(userId);
    }

    public long refreshTokenExpirationSeconds() {
        return refreshTokenExpirationSeconds;
    }

    private String generateRawToken() {
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    static String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 not available", ex);
        }
    }

    public record IssuedRefreshToken(String token, long expiresInSeconds) {
    }
}
