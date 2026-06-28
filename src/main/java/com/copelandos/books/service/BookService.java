package com.copelandos.books.service;

import com.copelandos.books.dto.BookCreateRequest;
import com.copelandos.books.dto.BookFilterCriteria;
import com.copelandos.books.dto.BookResponse;
import com.copelandos.books.dto.BookUpdateRequest;
import com.copelandos.books.entity.Book;
import com.copelandos.books.entity.BookGenre;
import com.copelandos.books.entity.ReadingStatus;
import com.copelandos.books.mapper.BookMapper;
import com.copelandos.books.repository.BookRepository;
import com.copelandos.books.specification.BookSpecification;
import com.copelandos.common.audit.AuditService;
import com.copelandos.common.dto.PageResponse;
import com.copelandos.common.enums.Visibility;
import com.copelandos.common.exception.ResourceNotFoundException;
import com.copelandos.common.service.OwnedContentAccessHelper;
import com.copelandos.security.UserPrincipal;
import com.copelandos.users.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final BookMapper bookMapper;
    private final OwnedContentAccessHelper accessHelper;
    private final AuditService auditService;

    public BookService(
            BookRepository bookRepository,
            BookMapper bookMapper,
            OwnedContentAccessHelper accessHelper,
            AuditService auditService
    ) {
        this.bookRepository = bookRepository;
        this.bookMapper = bookMapper;
        this.accessHelper = accessHelper;
        this.auditService = auditService;
    }

    /**
     * Returns a paginated list of books visible to the caller, optionally filtered and sorted.
     *
     * @param currentUser authenticated caller, or {@code null} for guests (public books only)
     * @param criteria    optional filter criteria combined with AND semantics
     * @param pageable    pagination and sort parameters
     * @return page of book responses visible to the caller
     */
    @Transactional(readOnly = true)
    public PageResponse<BookResponse> list(UserPrincipal currentUser, BookFilterCriteria criteria, Pageable pageable) {
        Page<Book> page = bookRepository.findAll(
                BookSpecification.withFilters(currentUser, criteria),
                pageable
        );
        return PageResponse.from(page.map(bookMapper::toResponse));
    }

    /**
     * Returns a single book when the caller is permitted to view it.
     *
     * @param id          book identifier
     * @param currentUser authenticated caller, or {@code null} for guests
     * @return book response
     * @throws ResourceNotFoundException when the book does not exist
     */
    @Transactional(readOnly = true)
    public BookResponse getById(UUID id, UserPrincipal currentUser) {
        Book book = findBookOrThrow(id);
        accessHelper.assertCanView(currentUser, book, book.getVisibility());
        return bookMapper.toResponse(book);
    }

    /**
     * Creates a book owned by the authenticated user.
     *
     * @param request     validated create payload
     * @param currentUser authenticated caller
     * @return persisted book response
     */
    @Transactional
    public BookResponse create(BookCreateRequest request, UserPrincipal currentUser) {
        User owner = accessHelper.resolveOwner(currentUser);

        Book book = new Book();
        book.setTitle(request.title());
        book.setSubtitle(request.subtitle());
        book.setAuthor(request.author());
        book.setCoverImage(request.coverImage());
        book.setReadingStatus(request.readingStatus() != null
                ? request.readingStatus()
                : ReadingStatus.WANT_TO_READ);
        book.setGenre(request.genre() != null ? request.genre() : BookGenre.OTHER);
        book.setVisibility(request.visibility() != null ? request.visibility() : Visibility.PRIVATE);
        book.setOwner(owner);

        Book saved = bookRepository.save(book);
        auditService.bookCreated(owner.getId(), saved.getId(), saved.getTitle());
        return bookMapper.toResponse(saved);
    }

    /**
     * Partially updates a book when the caller is permitted to modify it.
     *
     * @param id          book identifier
     * @param request     validated patch payload; {@code null} fields are ignored
     * @param currentUser authenticated caller
     * @return updated book response
     * @throws ResourceNotFoundException when the book does not exist
     */
    @Transactional
    public BookResponse update(UUID id, BookUpdateRequest request, UserPrincipal currentUser) {
        Book book = findBookOrThrow(id);
        accessHelper.assertCanModify(currentUser, book);

        if (request.title() != null) {
            book.setTitle(request.title());
        }
        if (request.subtitle() != null) {
            book.setSubtitle(request.subtitle());
        }
        if (request.author() != null) {
            book.setAuthor(request.author());
        }
        if (request.coverImage() != null) {
            book.setCoverImage(request.coverImage());
        }
        if (request.readingStatus() != null) {
            book.setReadingStatus(request.readingStatus());
        }
        if (request.genre() != null) {
            book.setGenre(request.genre());
        }
        if (request.visibility() != null) {
            book.setVisibility(request.visibility());
        }

        return bookMapper.toResponse(bookRepository.save(book));
    }

    /**
     * Deletes a book when the caller is permitted to modify it.
     *
     * @param id          book identifier
     * @param currentUser authenticated caller
     * @throws ResourceNotFoundException when the book does not exist
     */
    @Transactional
    public void delete(UUID id, UserPrincipal currentUser) {
        Book book = findBookOrThrow(id);
        accessHelper.assertCanModify(currentUser, book);
        bookRepository.delete(book);
    }

    private Book findBookOrThrow(UUID id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found"));
    }
}
