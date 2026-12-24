package com.library.catalog.feature.book.service;

import com.library.catalog.common.exception.BusinessException;
import com.library.catalog.common.persistence.PageQuery;
import com.library.catalog.common.security.AnyRole;
import com.library.catalog.common.security.StaffOnly;
import com.library.catalog.feature.author.dto.AuthorResponse;
import com.library.catalog.feature.author.service.AuthorService;
import com.library.catalog.feature.book.dto.BookResponse;
import com.library.catalog.feature.book.dto.BookSearchRequest;
import com.library.catalog.feature.book.dto.BookSummaryResponse;
import com.library.catalog.feature.book.dto.CreateBookRequest;
import com.library.catalog.feature.book.dto.NamedReference;
import com.library.catalog.feature.book.dto.UpdateBookRequest;
import com.library.catalog.feature.book.entity.Book;
import com.library.catalog.feature.book.entity.BookDetails;
import com.library.catalog.feature.book.exception.BookErrorCode;
import com.library.catalog.feature.book.mapper.BookMapper;
import com.library.catalog.feature.book.repository.BookRepository;
import com.library.catalog.feature.book.repository.BookSpecifications;
import com.library.catalog.feature.category.dto.CategoryResponse;
import com.library.catalog.feature.category.service.CategoryService;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookService {

  private static final Set<String> SORTABLE = Set.of("title", "publishedYear", "createdAt");
  private static final Comparator<NamedReference> BY_NAME =
      Comparator.comparing(NamedReference::name);

  private final BookRepository bookRepository;
  private final BookMapper bookMapper;
  private final AuthorService authorService;
  private final CategoryService categoryService;

  @AnyRole
  public Page<BookSummaryResponse> search(BookSearchRequest request, PageQuery page) {
    Page<Book> books =
        bookRepository.findAll(
            Specification.allOf(filters(request)), page.toPageable(SORTABLE, Sort.by("title")));
    Map<UUID, NamedReference> authors =
        authorService
            .getAllById(
                books.stream()
                    .flatMap(book -> book.getAuthorIds().stream())
                    .collect(Collectors.toSet()))
            .stream()
            .map(bookMapper::toReference)
            .collect(Collectors.toMap(NamedReference::id, Function.identity()));
    return books.map(book ->
        bookMapper.toSummary(
            book,
            book.getAuthorIds().stream()
                .map(authors::get)
                .filter(Objects::nonNull)
                .sorted(BY_NAME)
                .toList()));
  }

  @AnyRole
  public BookResponse getById(UUID id) {
    return toResponse(find(id));
  }

  @StaffOnly
  @Transactional
  public BookResponse create(CreateBookRequest request) {
    if (request.isbn() != null && bookRepository.existsByIsbn(request.isbn())) {
      throw new BusinessException(BookErrorCode.BOOK_ISBN_EXISTS);
    }
    BookDetails details = bookMapper.toDetails(request);
    requireValidReferences(details, Set.of());
    return toResponse(bookRepository.save(Book.create(details)));
  }

  @StaffOnly
  @Transactional
  public BookResponse update(UUID id, UpdateBookRequest request) {
    Book book = find(id);
    book.requireVersion(request.version());
    if (request.isbn() != null && bookRepository.existsByIsbnAndIdNot(request.isbn(), id)) {
      throw new BusinessException(BookErrorCode.BOOK_ISBN_EXISTS);
    }
    BookDetails details = bookMapper.toDetails(request);
    requireValidReferences(details, book.getCategoryIds());
    book.changeDetails(details);
    return toResponse(bookRepository.saveAndFlush(book));
  }

  @StaffOnly
  @Transactional
  public BookResponse deactivate(UUID id) {
    Book book = find(id);
    book.deactivate();
    return toResponse(bookRepository.saveAndFlush(book));
  }

  @StaffOnly
  @Transactional
  public BookResponse activate(UUID id) {
    Book book = find(id);
    book.activate();
    return toResponse(bookRepository.saveAndFlush(book));
  }

  private List<Specification<Book>> filters(BookSearchRequest request) {
    List<Specification<Book>> filters = new ArrayList<>();
    if (request.q() != null && !request.q().isBlank()) {
      filters.add(
          BookSpecifications.matches(request.q(), authorService.findIdsByName(request.q())));
    }
    if (request.authorId() != null) {
      filters.add(BookSpecifications.hasAuthor(request.authorId()));
    }
    if (request.categoryId() != null) {
      filters.add(BookSpecifications.hasCategory(request.categoryId()));
    }
    if (request.isActive() != null) {
      filters.add(BookSpecifications.isActive(request.isActive()));
    }
    return filters;
  }

  /** A retired category may stay on a book that already has it, but cannot be newly assigned. */
  private void requireValidReferences(BookDetails details, Set<UUID> currentCategoryIds) {
    List<AuthorResponse> authors = authorService.getAllById(details.authorIds());
    List<CategoryResponse> categories = categoryService.getAllById(details.categoryIds());
    boolean valid =
        authors.size() == details.authorIds().size()
            && categories.size() == details.categoryIds().size()
            && categories.stream()
                .allMatch(
                    category -> category.isActive() || currentCategoryIds.contains(category.id()));
    if (!valid) {
      throw new BusinessException(BookErrorCode.BOOK_REFERENCE_INVALID);
    }
  }

  private BookResponse toResponse(Book book) {
    return bookMapper.toResponse(
        book,
        authorService.getAllById(book.getAuthorIds()).stream()
            .map(bookMapper::toReference)
            .sorted(BY_NAME)
            .toList(),
        categoryService.getAllById(book.getCategoryIds()).stream()
            .map(bookMapper::toReference)
            .sorted(BY_NAME)
            .toList());
  }

  private Book find(UUID id) {
    return bookRepository
        .findById(id)
        .orElseThrow(() -> new BusinessException(BookErrorCode.BOOK_NOT_FOUND));
  }
}
