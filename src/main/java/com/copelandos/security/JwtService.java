package com.copelandos.security;

import com.copelandos.auth.exception.InvalidTokenException;
import com.copelandos.config.properties.CopelandOsProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

/**
 * Signs and validates HMAC-SHA JWT access tokens.
 * Access tokens include a {@code tv} (token version) claim for invalidation without a denylist.
 */
@Component
public class JwtService {

    public static final String TOKEN_VERSION_CLAIM = "tv";

    private final CopelandOsProperties copelandOsProperties;
    private final SecretKey secretKey;

    public JwtService(CopelandOsProperties copelandOsProperties) {
        this.copelandOsProperties = copelandOsProperties;
        this.secretKey = Keys.hmacShaKeyFor(
                copelandOsProperties.jwt().secret().getBytes(StandardCharsets.UTF_8)
        );
    }

    public String generateAccessToken(UserPrincipal principal) {
        Instant now = Instant.now();
        Instant expiry = now.plusSeconds(accessTokenExpirationSeconds());

        return Jwts.builder()
                .subject(principal.getUsername())
                .id(UUID.randomUUID().toString())
                .claim("uid", principal.getId().toString())
                .claim("mcp", principal.isMustChangePassword())
                .claim(TOKEN_VERSION_CLAIM, principal.getTokenVersion())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(secretKey)
                .compact();
    }

    public long accessTokenExpirationSeconds() {
        return copelandOsProperties.jwt().accessTokenExpirationSeconds();
    }

    public Claims parseToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException | IllegalArgumentException ex) {
            throw new InvalidTokenException("Invalid or expired access token");
        }
    }

    public String extractUsername(Claims claims) {
        return claims.getSubject();
    }

    public long extractTokenVersion(Claims claims) {
        Number version = claims.get(TOKEN_VERSION_CLAIM, Number.class);
        return version != null ? version.longValue() : 0L;
    }

    public boolean isTokenVersionValid(Claims claims, long currentTokenVersion) {
        return extractTokenVersion(claims) == currentTokenVersion;
    }
}
