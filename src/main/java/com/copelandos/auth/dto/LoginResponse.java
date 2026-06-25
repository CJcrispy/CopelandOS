package com.copelandos.auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * JWT login response returned by {@code POST /api/auth/login}.
 */
public record LoginResponse(
        @JsonProperty("accessToken") String accessToken,
        @JsonProperty("tokenType") String tokenType,
        @JsonProperty("expiresIn") long expiresIn
) {
    public static LoginResponse bearer(String accessToken, long expiresInSeconds) {
        return new LoginResponse(accessToken, "Bearer", expiresInSeconds);
    }
}
