package com.copelandos.books.dto;

import com.copelandos.common.enums.Visibility;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BookRequest(
        @NotBlank String title,
        String author,
        @NotNull Visibility visibility
) {
}
