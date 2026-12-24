package com.library.catalog.feature.book.dto;

import java.util.List;
import java.util.UUID;

public record BookResponse(
    UUID id,
    String title,
    String isbn,
    String publisher,
    Integer publishedYear,
    String description,
    List<NamedReference> authors,
    List<NamedReference> categories,
    boolean isActive,
    long version) {}
