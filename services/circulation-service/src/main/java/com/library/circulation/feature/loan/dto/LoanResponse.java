package com.library.circulation.feature.loan.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record LoanResponse(
    UUID id,
    UUID memberId,
    UUID bookId,
    String bookTitle,
    UUID bookCopyId,
    String copyBarcode,
    String status,
    Instant borrowedAt,
    LocalDate dueOn,
    Instant returnedAt,
    boolean isOverdue,
    int renewalCount,
    String rejectionReason,
    long version) {}
