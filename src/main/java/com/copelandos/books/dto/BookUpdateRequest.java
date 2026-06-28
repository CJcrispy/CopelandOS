package com.copelandos.books.dto;

import com.copelandos.books.entity.BookGenre;
import com.copelandos.books.entity.ReadingStatus;
import com.copelandos.common.enums.Visibility;
import jakarta.validation.constraints.Size;

public record BookUpdateRequest(
        @Size(max = 255) String title,
        @Size(max = 255) String subtitle,
        @Size(max = 255) String author,
        @Size(max = 2048) String coverImage,
        ReadingStatus readingStatus,
        BookGenre genre,
        Visibility visibility
) {
}
