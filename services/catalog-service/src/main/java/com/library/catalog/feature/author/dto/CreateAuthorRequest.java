package com.library.catalog.feature.author.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateAuthorRequest(@NotBlank @Size(max = 200) String fullName) {}
