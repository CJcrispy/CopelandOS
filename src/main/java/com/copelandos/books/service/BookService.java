package com.copelandos.books.service;

import com.copelandos.books.dto.BookRequest;
import com.copelandos.books.dto.BookResponse;
import com.copelandos.books.entity.Book;
import com.copelandos.books.mapper.BookMapper;
import com.copelandos.books.repository.BookRepository;
import com.copelandos.common.enums.Visibility;
import com.copelandos.common.exception.ResourceNotFoundException;
import com.copelandos.security.OwnershipAuthorizationService;
import com.copelandos.security.UserPrincipal;
import com.copelandos.security.VisibilityAuthorizationService;
import com.copelandos.users.entity.User;
import com.copelandos.users.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final BookMapper bookMapper;
    private final OwnershipAuthorizationService ownershipAuthorizationService;
    private final VisibilityAuthorizationService visibilityAuthorizationService;

    public BookService(
            BookRepository bookRepository,
            UserRepository userRepository,
            BookMapper bookMapper,
            OwnershipAuthorizationService ownershipAuthorizationService,
            VisibilityAuthorizationService visibilityAuthorizationService
    ) {
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.bookMapper = bookMapper;
        this.ownershipAuthorizationService = ownershipAuthorizationService;
        this.visibilityAuthorizationService = visibilityAuthorizationService;
    }

    @Transactional(readOnly = true)
    public List<BookResponse> listVisibleBooks(UserPrincipal currentUser) {
        if (currentUser == null) {
            return bookRepository.findAllByVisibilityWithOwner(Visibility.PUBLIC).stream()
                    .map(bookMapper::toResponse)
                    .toList();
        }
        if (currentUser.hasRole(com.copelandos.users.entity.Role.OWNER)) {
            return bookRepository.findAll().stream()
                    .map(bookMapper::toResponse)
                    .toList();
        }
        return bookRepository.findAll().stream()
                .filter(book -> visibilityAuthorizationService.canView(currentUser, book, book.getVisibility()))
                .map(bookMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public BookResponse getById(UUID id, UserPrincipal currentUser) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found"));
        if (!visibilityAuthorizationService.canView(currentUser, book, book.getVisibility())) {
            throw new AccessDeniedException("You do not have permission to view this book");
        }
        return bookMapper.toResponse(book);
    }

    @Transactional
    public BookResponse create(BookRequest request, UserPrincipal currentUser) {
        User owner = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Book book = new Book();
        book.setTitle(request.title());
        book.setAuthor(request.author());
        book.setVisibility(request.visibility() != null ? request.visibility() : Visibility.PRIVATE);
        book.setOwner(owner);
        return bookMapper.toResponse(bookRepository.save(book));
    }

    @Transactional
    public BookResponse update(UUID id, BookRequest request, UserPrincipal currentUser) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found"));
        ownershipAuthorizationService.assertCanModify(currentUser, book);

        book.setTitle(request.title());
        book.setAuthor(request.author());
        if (request.visibility() != null) {
            book.setVisibility(request.visibility());
        }
        return bookMapper.toResponse(bookRepository.save(book));
    }

    @Transactional
    public void delete(UUID id, UserPrincipal currentUser) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found"));
        ownershipAuthorizationService.assertCanModify(currentUser, book);
        bookRepository.delete(book);
    }
}
