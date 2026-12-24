package com.library.inventory.feature.bookcopy.dto;

import java.util.UUID;

/** Lost copies are not part of the total. */
public record BookAvailabilityResponse(UUID bookId, long totalCopies, long availableCopies) {}
