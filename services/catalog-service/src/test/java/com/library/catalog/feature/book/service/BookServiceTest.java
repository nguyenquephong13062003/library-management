package com.library.catalog.feature.book.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.library.catalog.common.exception.BusinessException;
import com.library.catalog.feature.author.dto.AuthorResponse;
import com.library.catalog.feature.author.service.AuthorService;
import com.library.catalog.feature.book.dto.CreateBookRequest;
import com.library.catalog.feature.book.exception.BookErrorCode;
import com.library.catalog.feature.book.mapper.BookMapper;
import com.library.catalog.feature.book.repository.BookRepository;
import com.library.catalog.feature.category.dto.CategoryResponse;
import com.library.catalog.feature.category.service.CategoryService;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

  private static final UUID AUTHOR_ID = UUID.randomUUID();
  private static final UUID CATEGORY_ID = UUID.randomUUID();
  private static final CreateBookRequest REQUEST =
      new CreateBookRequest(
          "Dế Mèn phiêu lưu ký",
          "9780000000001",
          null,
          null,
          null,
          Set.of(AUTHOR_ID),
          Set.of(CATEGORY_ID));

  @Mock private BookRepository bookRepository;
  @Mock private AuthorService authorService;
  @Mock private CategoryService categoryService;
  private BookService bookService;

  @BeforeEach
  void setUp() {
    bookService =
        new BookService(
            bookRepository, Mappers.getMapper(BookMapper.class), authorService, categoryService);
  }

  @Test
  void create_validReferences_savesActiveBook() {
    given(authorService.getAllById(Set.of(AUTHOR_ID)))
        .willReturn(List.of(new AuthorResponse(AUTHOR_ID, "Tô Hoài", 0)));
    given(categoryService.getAllById(Set.of(CATEGORY_ID))).willReturn(List.of(category(true)));
    given(bookRepository.save(any())).willAnswer(call -> call.getArgument(0));

    var response = bookService.create(REQUEST);

    assertThat(response.isActive()).isTrue();
    assertThat(response.authors()).extracting("name").containsExactly("Tô Hoài");
  }

  @Test
  void create_isbnAlreadyUsed_isRejectedBeforeSaving() {
    given(bookRepository.existsByIsbn(REQUEST.isbn())).willReturn(true);

    assertRejected(BookErrorCode.BOOK_ISBN_EXISTS);
  }

  @Test
  void create_inactiveCategory_isRejectedBeforeSaving() {
    given(authorService.getAllById(Set.of(AUTHOR_ID)))
        .willReturn(List.of(new AuthorResponse(AUTHOR_ID, "Tô Hoài", 0)));
    given(categoryService.getAllById(Set.of(CATEGORY_ID))).willReturn(List.of(category(false)));

    assertRejected(BookErrorCode.BOOK_REFERENCE_INVALID);
  }

  private void assertRejected(BookErrorCode expected) {
    assertThatThrownBy(() -> bookService.create(REQUEST))
        .isInstanceOfSatisfying(
            BusinessException.class, ex -> assertThat(ex.getErrorCode()).isEqualTo(expected));
    verify(bookRepository, never()).save(any());
  }

  private static CategoryResponse category(boolean active) {
    return new CategoryResponse(CATEGORY_ID, "KIDS", "Thiếu nhi", 0, active, 0);
  }
}
