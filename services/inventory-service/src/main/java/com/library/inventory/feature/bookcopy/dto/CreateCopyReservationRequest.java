package com.library.inventory.feature.bookcopy.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record CreateCopyReservationRequest(@NotNull UUID loanId, @NotNull UUID bookId) {}
