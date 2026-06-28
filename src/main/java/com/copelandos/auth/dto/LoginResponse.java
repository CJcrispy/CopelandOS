package com.copelandos.auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * JWT login and refresh response.
 */
public record LoginResponse(
        @JsonProperty("accessToken") String accessToken,
        @JsonProperty("tokenType") String tokenType,
        @JsonProperty("expiresIn") long expiresIn,
        @JsonProperty("refreshToken") String refreshToken,
        @JsonProperty("refreshExpiresIn") long refreshExpiresIn
) {
    public static LoginResponse bearer(
            String accessToken,
            long expiresInSeconds,
            String refreshToken,
            long refreshExpiresInSeconds
    ) {
        return new LoginResponse(
                accessToken,
                "Bearer",
                expiresInSeconds,
                refreshToken,
                refreshExpiresInSeconds
        );
    }
}
