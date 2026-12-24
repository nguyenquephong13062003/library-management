package com.library.inventory.feature.bookcopy.controller;

import com.library.inventory.common.persistence.PageQuery;
import com.library.inventory.common.response.ApiResponse;
import com.library.inventory.feature.bookcopy.dto.BookAvailabilityResponse;
import com.library.inventory.feature.bookcopy.dto.BookCopyResponse;
import com.library.inventory.feature.bookcopy.dto.BookCopySearchRequest;
import com.library.inventory.feature.bookcopy.dto.CreateBookCopyRequest;
import com.library.inventory.feature.bookcopy.service.BookCopyService;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/book-copies")
@RequiredArgsConstructor
public class BookCopyController {

  private final BookCopyService bookCopyService;

  @GetMapping
  public ApiResponse<List<BookCopyResponse>> search(
      @Valid @ParameterObject BookCopySearchRequest request,
      @Valid @ParameterObject PageQuery page) {
    return ApiResponse.of(bookCopyService.search(request, page));
  }

  @GetMapping("/availability")
  public ApiResponse<BookAvailabilityResponse> getAvailability(@RequestParam UUID bookId) {
    return ApiResponse.of(bookCopyService.getAvailability(bookId));
  }

  @GetMapping("/{id}")
  public ApiResponse<BookCopyResponse> getById(@PathVariable UUID id) {
    return ApiResponse.of(bookCopyService.getById(id));
  }

  @PostMapping
  public ResponseEntity<ApiResponse<BookCopyResponse>> create(
      @Valid @RequestBody CreateBookCopyRequest request) {
    BookCopyResponse copy = bookCopyService.create(request);
    return ResponseEntity.created(URI.create("/api/v1/book-copies/" + copy.id()))
        .body(ApiResponse.of(copy));
  }

  @PostMapping("/{id}/mark-damaged")
  public ApiResponse<BookCopyResponse> markDamaged(@PathVariable UUID id) {
    return ApiResponse.of(bookCopyService.markDamaged(id));
  }

  @PostMapping("/{id}/mark-repaired")
  public ApiResponse<BookCopyResponse> markRepaired(@PathVariable UUID id) {
    return ApiResponse.of(bookCopyService.markRepaired(id));
  }

  @PostMapping("/{id}/mark-lost")
  public ApiResponse<BookCopyResponse> markLost(@PathVariable UUID id) {
    return ApiResponse.of(bookCopyService.markLost(id));
  }
}
