package com.library.fine.feature.fine.messaging;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/** The fields of circulation.loan.returned.v1 used here; see contracts/events. */
public record LoanReturnedMessage(
    UUID messageId,
    String correlationId,
    UUID loanId,
    UUID memberId,
    UUID memberUserId,
    String bookTitle,
    LocalDate dueOn,
    Instant returnedAt) {}
