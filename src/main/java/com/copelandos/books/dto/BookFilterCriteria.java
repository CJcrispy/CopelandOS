package com.copelandos.books.dto;

import com.copelandos.books.entity.BookGenre;
import com.copelandos.books.entity.ReadingStatus;

public record BookFilterCriteria(
        BookGenre genre,
        String author,
        ReadingStatus readingStatus,
        String title
) {
}
