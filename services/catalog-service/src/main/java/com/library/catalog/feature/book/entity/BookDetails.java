package com.library.catalog.feature.book.entity;

import java.util.Set;
import java.util.UUID;

/** The part of a book that staff can edit. */
public record BookDetails(
    String title,
    String isbn,
    String publisher,
    Integer publishedYear,
    String description,
    Set<UUID> authorIds,
    Set<UUID> categoryIds) {}
