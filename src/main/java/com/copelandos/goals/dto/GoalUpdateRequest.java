package com.copelandos.goals.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record GoalUpdateRequest(
        @NotBlank @Size(max = 100) String title,
        @NotNull Boolean done
) {
}
