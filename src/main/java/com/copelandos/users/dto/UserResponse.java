package com.copelandos.users.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String username,
        String email,
        String displayName,
        boolean enabled,
        boolean mustChangePassword,
        List<String> roles,
        Instant createdAt,
        Instant updatedAt
) {
}
