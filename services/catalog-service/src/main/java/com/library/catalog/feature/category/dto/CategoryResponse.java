package com.library.catalog.feature.category.dto;

import java.util.UUID;

public record CategoryResponse(
    UUID id, String code, String name, int sortOrder, boolean isActive, long version) {}
