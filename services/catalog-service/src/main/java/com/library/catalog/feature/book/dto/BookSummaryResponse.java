package com.library.catalog.feature.book.dto;

import java.util.List;
import java.util.UUID;

public record BookSummaryResponse(
    UUID id, String title, String isbn, List<NamedReference> authors, boolean isActive) {}
