package com.library.inventory.feature.bookcopy.service;

import com.library.inventory.common.exception.BusinessException;
import com.library.inventory.common.persistence.PageQuery;
import com.library.inventory.common.security.AnyRole;
import com.library.inventory.common.security.StaffOnly;
import com.library.inventory.feature.bookcopy.client.CatalogClient;
import com.library.inventory.feature.bookcopy.dto.BookAvailabilityResponse;
import com.library.inventory.feature.bookcopy.dto.BookCopyResponse;
import com.library.inventory.feature.bookcopy.dto.BookCopySearchRequest;
import com.library.inventory.feature.bookcopy.dto.CreateBookCopyRequest;
import com.library.inventory.feature.bookcopy.entity.BookCopy;
import com.library.inventory.feature.bookcopy.exception.BookCopyErrorCode;
import com.library.inventory.feature.bookcopy.mapper.BookCopyMapper;
import com.library.inventory.feature.bookcopy.repository.BookCopyRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookCopyService {

  private static final Set<String> SORTABLE = Set.of("barcode", "status", "createdAt");

  private final BookCopyRepository bookCopyRepository;
  private final BookCopyMapper bookCopyMapper;
  private final CatalogClient catalogClient;

  @StaffOnly
  public Page<BookCopyResponse> search(BookCopySearchRequest request, PageQuery page) {
    List<Specification<BookCopy>> filters = new ArrayList<>();
    if (request.bookId() != null) {
      filters.add(BookCopyRepository.hasBook(request.bookId()));
    }
    if (request.barcode() != null && !request.barcode().isBlank()) {
      filters.add(BookCopyRepository.hasBarcode(request.barcode()));
    }
    if (request.status() != null && !request.status().isEmpty()) {
      filters.add(BookCopyRepository.hasStatus(request.status()));
    }
    return bookCopyRepository
        .findAll(Specification.allOf(filters), page.toPageable(SORTABLE, Sort.by("barcode")))
        .map(bookCopyMapper::toResponse);
  }

  @AnyRole
  public BookAvailabilityResponse getAvailability(UUID bookId) {
    return bookCopyRepository.countAvailability(bookId);
  }

  @StaffOnly
  public BookCopyResponse getById(UUID id) {
    return bookCopyMapper.toResponse(find(id));
  }

  /** Runs without a transaction, so the HTTP call never holds a database connection. */
  @StaffOnly
  @Transactional(propagation = Propagation.NOT_SUPPORTED)
  public BookCopyResponse create(CreateBookCopyRequest request) {
    if (bookCopyRepository.existsByBarcode(request.barcode())) {
      throw new BusinessException(BookCopyErrorCode.BOOK_COPY_BARCODE_EXISTS);
    }
    if (!catalogClient.bookExists(request.bookId())) {
      throw new BusinessException(BookCopyErrorCode.BOOK_COPY_BOOK_INVALID);
    }
    BookCopy copy = BookCopy.create(request.bookId(), request.barcode());
    return bookCopyMapper.toResponse(bookCopyRepository.save(copy));
  }

  @StaffOnly
  @Transactional
  public BookCopyResponse markDamaged(UUID id) {
    return change(id, BookCopy::markDamaged);
  }

  @StaffOnly
  @Transactional
  public BookCopyResponse markRepaired(UUID id) {
    return change(id, BookCopy::markRepaired);
  }

  @StaffOnly
  @Transactional
  public BookCopyResponse markLost(UUID id) {
    return change(id, BookCopy::markLost);
  }

  private BookCopyResponse change(UUID id, Consumer<BookCopy> change) {
    BookCopy copy = find(id);
    change.accept(copy);
    return bookCopyMapper.toResponse(bookCopyRepository.saveAndFlush(copy));
  }

  private BookCopy find(UUID id) {
    return bookCopyRepository
        .findById(id)
        .orElseThrow(() -> new BusinessException(BookCopyErrorCode.BOOK_COPY_NOT_FOUND));
  }
}
