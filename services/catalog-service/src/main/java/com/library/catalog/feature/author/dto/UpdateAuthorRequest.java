package com.library.catalog.feature.author.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateAuthorRequest(
    @NotBlank @Size(max = 200) String fullName, @NotNull Long version) {}
