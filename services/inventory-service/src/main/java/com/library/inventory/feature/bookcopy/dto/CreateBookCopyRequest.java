package com.library.inventory.feature.bookcopy.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record CreateBookCopyRequest(
    @NotNull UUID bookId, @NotBlank @Size(max = 50) String barcode) {}
