package com.library.circulation.feature.loan.dto;

import java.time.LocalDate;
import java.util.UUID;

public record LoanSummaryResponse(
    UUID id,
    UUID memberId,
    UUID bookId,
    String bookTitle,
    String status,
    LocalDate dueOn,
    boolean isOverdue) {}
