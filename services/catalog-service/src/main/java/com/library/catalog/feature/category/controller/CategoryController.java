package com.library.catalog.feature.category.controller;

import com.library.catalog.common.persistence.PageQuery;
import com.library.catalog.common.response.ApiResponse;
import com.library.catalog.feature.category.dto.CategoryResponse;
import com.library.catalog.feature.category.dto.CreateCategoryRequest;
import com.library.catalog.feature.category.dto.UpdateCategoryRequest;
import com.library.catalog.feature.category.service.CategoryService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
public class CategoryController {

  private final CategoryService categoryService;

  @GetMapping
  public ApiResponse<List<CategoryResponse>> list(
      @RequestParam(required = false) Boolean isActive, @Valid @ParameterObject PageQuery page) {
    return ApiResponse.of(categoryService.list(isActive, page));
  }

  @GetMapping("/{id}")
  public ApiResponse<CategoryResponse> getById(@PathVariable UUID id) {
    return ApiResponse.of(categoryService.getById(id));
  }

  @PostMapping
  public ResponseEntity<ApiResponse<CategoryResponse>> create(
      @Valid @RequestBody CreateCategoryRequest request) {
    CategoryResponse category = categoryService.create(request);
    return ResponseEntity.created(URI.create("/api/v1/categories/" + category.id()))
        .body(ApiResponse.of(category));
  }

  @PutMapping("/{id}")
  public ApiResponse<CategoryResponse> update(
      @PathVariable UUID id, @Valid @RequestBody UpdateCategoryRequest request) {
    return ApiResponse.of(categoryService.update(id, request));
  }
}
