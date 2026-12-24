package com.library.circulation.feature.loan.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record CreateLoanRequest(@NotNull UUID memberId, @NotNull UUID bookId) {}
