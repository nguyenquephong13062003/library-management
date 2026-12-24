package com.library.catalog.feature.category.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record UpdateCategoryRequest(
    @NotBlank @Size(max = 100) String name,
    @NotNull @PositiveOrZero Integer sortOrder,
    @NotNull Boolean isActive,
    @NotNull Long version) {}
