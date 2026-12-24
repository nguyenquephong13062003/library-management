package com.library.catalog.feature.book.dto;

import jakarta.validation.constraints.Size;
import java.util.UUID;

/** Query parameters of the book search. */
public record BookSearchRequest(
    @Size(max = 100) String q, UUID authorId, UUID categoryId, Boolean isActive) {}
