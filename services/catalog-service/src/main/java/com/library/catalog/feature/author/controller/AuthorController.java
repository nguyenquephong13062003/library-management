package com.library.catalog.feature.author.controller;

import com.library.catalog.common.persistence.PageQuery;
import com.library.catalog.common.response.ApiResponse;
import com.library.catalog.feature.author.dto.AuthorResponse;
import com.library.catalog.feature.author.dto.CreateAuthorRequest;
import com.library.catalog.feature.author.dto.UpdateAuthorRequest;
import com.library.catalog.feature.author.service.AuthorService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/authors")
@RequiredArgsConstructor
public class AuthorController {

  private final AuthorService authorService;

  @GetMapping
  public ApiResponse<List<AuthorResponse>> search(
      @RequestParam(required = false) @Size(max = 100) String q,
      @Valid @ParameterObject PageQuery page) {
    return ApiResponse.of(authorService.search(q, page));
  }

  @GetMapping("/{id}")
  public ApiResponse<AuthorResponse> getById(@PathVariable UUID id) {
    return ApiResponse.of(authorService.getById(id));
  }

  @PostMapping
  public ResponseEntity<ApiResponse<AuthorResponse>> create(
      @Valid @RequestBody CreateAuthorRequest request) {
    AuthorResponse author = authorService.create(request);
    return ResponseEntity.created(URI.create("/api/v1/authors/" + author.id()))
        .body(ApiResponse.of(author));
  }

  @PutMapping("/{id}")
  public ApiResponse<AuthorResponse> update(
      @PathVariable UUID id, @Valid @RequestBody UpdateAuthorRequest request) {
    return ApiResponse.of(authorService.update(id, request));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable UUID id) {
    authorService.delete(id);
    return ResponseEntity.noContent().build();
  }
}
