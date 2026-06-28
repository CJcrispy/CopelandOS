package com.copelandos.users.dto;

import com.copelandos.auth.validation.ValidPassword;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record UserCreateRequest(
        @NotBlank @Size(max = 50) String username,
        @NotBlank @Email String email,
        @NotBlank @Size(max = 100) String displayName,
        @NotBlank @Size(max = 128) @ValidPassword String password,
        Set<@NotBlank @Size(max = 50) String> roles,
        Boolean enabled
) {
}
