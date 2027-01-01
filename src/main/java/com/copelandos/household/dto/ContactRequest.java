package com.copelandos.household.dto;

import com.copelandos.common.enums.Visibility;
import com.copelandos.household.entity.ContactCategory;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/** Used for create and for full replacement (PUT): an omitted field is cleared. */
public record ContactRequest(
        UUID personId,
        @NotBlank @Size(max = 255) String name,
        @NotNull ContactCategory category,
        @Size(max = 255) String organization,
        @Size(max = 50) String phone,
        @Email @Size(max = 255) String email,
        @Size(max = 500) String address,
        @Size(max = 5000) String notes,
        Visibility visibility
) {
}
