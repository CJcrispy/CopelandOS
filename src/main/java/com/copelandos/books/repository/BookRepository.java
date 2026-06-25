package com.copelandos.books.repository;

import com.copelandos.books.entity.Book;
import com.copelandos.common.enums.Visibility;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface BookRepository extends JpaRepository<Book, UUID> {

    @Query("SELECT b FROM Book b JOIN FETCH b.owner WHERE b.visibility = :visibility")
    List<Book> findAllByVisibilityWithOwner(Visibility visibility);
}
