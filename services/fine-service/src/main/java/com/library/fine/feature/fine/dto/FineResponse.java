package com.library.fine.feature.fine.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record FineResponse(
    UUID id,
    UUID loanId,
    UUID memberId,
    String bookTitle,
    LocalDate dueOn,
    LocalDate returnedOn,
    int daysLate,
    BigDecimal dailyRate,
    BigDecimal amount,
    Instant createdAt) {}
