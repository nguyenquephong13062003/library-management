package com.library.inventory.feature.bookcopy.dto;

import com.library.inventory.feature.bookcopy.entity.BookCopyStatus;
import jakarta.validation.constraints.Size;
import java.util.Set;
import java.util.UUID;

/** Query parameters of the copy list. */
public record BookCopySearchRequest(
    UUID bookId, @Size(max = 50) String barcode, Set<BookCopyStatus> status) {}
