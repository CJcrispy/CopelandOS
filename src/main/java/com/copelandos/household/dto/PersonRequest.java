package com.copelandos.household.dto;

import com.copelandos.common.enums.Visibility;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** Used for create and for full replacement (PUT): an omitted field is cleared. */
public record PersonRequest(
        @NotBlank @Size(max = 255) String name,
        LocalDate birthDate,
        @Size(max = 5000) String notes,
        Visibility visibility
) {
}
