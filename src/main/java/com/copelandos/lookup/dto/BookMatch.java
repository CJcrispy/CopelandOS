package com.copelandos.lookup.dto;

import com.copelandos.books.entity.BookGenre;

/**
 * A book found by name, for the user to pick and check. Nothing is saved.
 */
public record BookMatch(
        String title,
        String subtitle,
        String author,
        String coverImage,
        BookGenre genre,
        Integer firstPublishYear
) {
}
