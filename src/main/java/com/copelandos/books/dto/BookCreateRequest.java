package com.copelandos.books.dto;

import com.copelandos.books.entity.BookGenre;
import com.copelandos.books.entity.ReadingStatus;
import com.copelandos.common.enums.Visibility;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BookCreateRequest(
        @NotBlank @Size(max = 255) String title,
        @Size(max = 255) String subtitle,
        @Size(max = 255) String author,
        @Size(max = 2048) String coverImage,
        ReadingStatus readingStatus,
        @NotNull BookGenre genre,
        @NotNull Visibility visibility
) {
}
