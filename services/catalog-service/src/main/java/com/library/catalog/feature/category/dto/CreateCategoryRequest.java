package com.library.catalog.feature.category.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record CreateCategoryRequest(
    @NotBlank @Size(max = 50) @Pattern(regexp = "[A-Z0-9_]+") String code,
    @NotBlank @Size(max = 100) String name,
    @NotNull @PositiveOrZero Integer sortOrder) {}
