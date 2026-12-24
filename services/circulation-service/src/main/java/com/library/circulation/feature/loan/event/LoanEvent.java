package com.library.circulation.feature.loan.event;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.library.circulation.feature.loan.entity.Loan;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/** Body of every circulation.loan.* message; see contracts/events. */
public record LoanEvent(
    UUID messageId,
    Instant occurredAt,
    int schemaVersion,
    String traceId,
    String correlationId,
    UUID loanId,
    UUID memberId,
    UUID memberUserId,
    String bookTitle,
    LocalDate dueOn,
    @JsonInclude(JsonInclude.Include.NON_NULL) Instant returnedAt) {

  private static final int SCHEMA_VERSION = 1;

  public static LoanEvent of(Loan loan, Instant now, String traceId, String correlationId) {
    return new LoanEvent(
        UUID.randomUUID(),
        now,
        SCHEMA_VERSION,
        traceId,
        correlationId,
        loan.getId(),
        loan.getMemberId(),
        loan.getMemberUserId(),
        loan.getBookTitle(),
        loan.getDueOn(),
        loan.getReturnedAt());
  }
}
