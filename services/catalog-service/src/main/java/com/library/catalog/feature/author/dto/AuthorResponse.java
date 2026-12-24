package com.library.catalog.feature.author.dto;

import java.util.UUID;

public record AuthorResponse(UUID id, String fullName, long version) {}
