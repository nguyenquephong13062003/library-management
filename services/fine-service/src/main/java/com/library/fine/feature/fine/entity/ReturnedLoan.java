package com.library.fine.feature.fine.entity;

import java.time.LocalDate;
import java.util.UUID;

/** What the fine calculation needs to know about a returned loan. */
public record ReturnedLoan(
    UUID loanId,
    UUID memberId,
    UUID memberUserId,
    String bookTitle,
    LocalDate dueOn,
    LocalDate returnedOn) {

  public boolean isLate() {
    return returnedOn.isAfter(dueOn);
  }
}
