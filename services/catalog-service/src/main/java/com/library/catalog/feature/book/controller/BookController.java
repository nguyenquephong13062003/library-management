package com.library.catalog.feature.book.controller;

import com.library.catalog.common.persistence.PageQuery;
import com.library.catalog.common.response.ApiResponse;
import com.library.catalog.feature.book.dto.BookResponse;
import com.library.catalog.feature.book.dto.BookSearchRequest;
import com.library.catalog.feature.book.dto.BookSummaryResponse;
import com.library.catalog.feature.book.dto.CreateBookRequest;
import com.library.catalog.feature.book.dto.UpdateBookRequest;
import com.library.catalog.feature.book.service.BookService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/books")
@RequiredArgsConstructor
public class BookController {

  private final BookService bookService;

  @GetMapping
  public ApiResponse<List<BookSummaryResponse>> search(
      @Valid @ParameterObject BookSearchRequest request, @Valid @ParameterObject PageQuery page) {
    return ApiResponse.of(bookService.search(request, page));
  }

  @GetMapping("/{id}")
  public ApiResponse<BookResponse> getById(@PathVariable UUID id) {
    return ApiResponse.of(bookService.getById(id));
  }

  @PostMapping
  public ResponseEntity<ApiResponse<BookResponse>> create(
      @Valid @RequestBody CreateBookRequest request) {
    BookResponse book = bookService.create(request);
    return ResponseEntity.created(URI.create("/api/v1/books/" + book.id()))
        .body(ApiResponse.of(book));
  }

  @PutMapping("/{id}")
  public ApiResponse<BookResponse> update(
      @PathVariable UUID id, @Valid @RequestBody UpdateBookRequest request) {
    return ApiResponse.of(bookService.update(id, request));
  }

  @PostMapping("/{id}/deactivate")
  public ApiResponse<BookResponse> deactivate(@PathVariable UUID id) {
    return ApiResponse.of(bookService.deactivate(id));
  }

  @PostMapping("/{id}/activate")
  public ApiResponse<BookResponse> activate(@PathVariable UUID id) {
    return ApiResponse.of(bookService.activate(id));
  }
}
