package com.copelandos.goals.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record GoalsCreateRequest(
        @NotNull @Min(2000) @Max(2100) Integer year,
        @NotEmpty @Size(max = 100) List<@NotBlank @Size(max = 100) String> titles
) {
}
