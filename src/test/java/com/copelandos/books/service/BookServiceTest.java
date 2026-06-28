package com.copelandos.books.service;

import com.copelandos.books.dto.BookCreateRequest;
import com.copelandos.books.dto.BookResponse;
import com.copelandos.books.dto.BookUpdateRequest;
import com.copelandos.books.entity.Book;
import com.copelandos.books.entity.BookGenre;
import com.copelandos.books.entity.ReadingStatus;
import com.copelandos.books.mapper.BookMapper;
import com.copelandos.books.repository.BookRepository;
import com.copelandos.common.audit.AuditService;
import com.copelandos.common.enums.Visibility;
import com.copelandos.common.exception.ResourceNotFoundException;
import com.copelandos.common.service.OwnedContentAccessHelper;
import com.copelandos.security.UserPrincipal;
import com.copelandos.users.entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private BookMapper bookMapper;

    @Mock
    private OwnedContentAccessHelper accessHelper;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private BookService bookService;

    @Test
    void createSetsOwnerAndSimplifiedFields() {
        UUID userId = UUID.randomUUID();
        UserPrincipal principal = org.mockito.Mockito.mock(UserPrincipal.class);

        User owner = new User();
        owner.setUsername("chris");
        when(accessHelper.resolveOwner(principal)).thenReturn(owner);

        Book saved = new Book();
        saved.setTitle("The Way of Kings");
        saved.setAuthor("Brandon Sanderson");
        saved.setGenre(BookGenre.FANTASY);
        saved.setReadingStatus(ReadingStatus.READING);
        saved.setVisibility(Visibility.PUBLIC);
        saved.setOwner(owner);
        when(bookRepository.save(any(Book.class))).thenReturn(saved);
        when(bookMapper.toResponse(saved)).thenReturn(
                new BookResponse(
                        UUID.randomUUID(),
                        saved.getTitle(),
                        null,
                        saved.getAuthor(),
                        null,
                        saved.getReadingStatus(),
                        saved.getGenre(),
                        saved.getVisibility(),
                        userId,
                        owner.getUsername(),
                        null,
                        null
                )
        );

        var request = new BookCreateRequest(
                "The Way of Kings",
                null,
                "Brandon Sanderson",
                null,
                ReadingStatus.READING,
                BookGenre.FANTASY,
                Visibility.PUBLIC
        );

        BookResponse response = bookService.create(request, principal);

        assertThat(response.title()).isEqualTo("The Way of Kings");
        assertThat(response.genre()).isEqualTo(BookGenre.FANTASY);
        verify(bookRepository).save(any(Book.class));
    }

    @Test
    void updateDeniesNonOwner() {
        UUID bookId = UUID.randomUUID();
        Book book = new Book();
        UserPrincipal principal = org.mockito.Mockito.mock(UserPrincipal.class);

        when(bookRepository.findById(bookId)).thenReturn(Optional.of(book));
        doThrow(new AccessDeniedException("denied"))
                .when(accessHelper).assertCanModify(principal, book);

        assertThatThrownBy(() -> bookService.update(bookId, new BookUpdateRequest(
                "Updated", null, null, null, null, null, null
        ), principal))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void getByIdThrowsWhenNotFound() {
        UUID bookId = UUID.randomUUID();
        when(bookRepository.findById(bookId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.getById(bookId, null))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
