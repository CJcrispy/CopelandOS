package com.copelandos.project.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProjectLabelCreateRequest(
        @NotBlank @Size(max = 100) String name
) {
}
