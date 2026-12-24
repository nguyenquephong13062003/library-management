package com.library.catalog.feature.book.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Set;
import java.util.UUID;

public record UpdateBookRequest(
    @NotBlank @Size(max = 300) String title,
    @Pattern(regexp = "[0-9]{13}") String isbn,
    @Size(max = 200) String publisher,
    @Min(1000) @Max(9999) Integer publishedYear,
    @Size(max = 5000) String description,
    @NotEmpty @Size(max = 20) Set<@NotNull UUID> authorIds,
    @NotEmpty @Size(max = 20) Set<@NotNull UUID> categoryIds,
    @NotNull Long version) {}
