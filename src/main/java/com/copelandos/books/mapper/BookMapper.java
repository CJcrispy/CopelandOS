package com.copelandos.books.mapper;

import com.copelandos.books.dto.BookResponse;
import com.copelandos.books.entity.Book;
import org.springframework.stereotype.Component;

@Component
public class BookMapper {

    public BookResponse toResponse(Book book) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getSubtitle(),
                book.getAuthor(),
                book.getCoverImage(),
                book.getReadingStatus(),
                book.getGenre(),
                book.getVisibility(),
                book.getOwner().getId(),
                book.getOwner().getUsername(),
                book.getCreatedAt(),
                book.getUpdatedAt()
        );
    }
}
