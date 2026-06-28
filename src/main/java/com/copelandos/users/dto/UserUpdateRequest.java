package com.copelandos.users.dto;

import com.copelandos.auth.validation.ValidPassword;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record UserUpdateRequest(
        @Email String email,
        @Size(max = 100) String displayName,
        @Size(max = 128) @ValidPassword String password,
        Set<@Size(max = 50) String> roles,
        Boolean enabled
) {
}
