package com.library.notification.feature.notification.messaging;

import java.time.LocalDate;
import java.util.UUID;

/** The fields of the due-soon and overdue messages used here; see contracts/events. */
public record LoanDueMessage(
    UUID messageId,
    String correlationId,
    UUID loanId,
    UUID memberId,
    UUID memberUserId,
    String bookTitle,
    LocalDate dueOn) {}
