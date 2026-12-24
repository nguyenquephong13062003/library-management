package com.library.inventory.feature.bookcopy.dto;

import java.util.UUID;

public record BookCopyResponse(UUID id, UUID bookId, String barcode, String status, long version) {}
