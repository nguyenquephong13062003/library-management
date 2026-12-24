package com.library.circulation.feature.loan.exception;

import com.library.circulation.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import org.springframework.http.HttpStatus;

@Getter
@Accessors(fluent = true)
@RequiredArgsConstructor
public enum LoanErrorCode implements ErrorCode {
  LOAN_NOT_FOUND(HttpStatus.NOT_FOUND),
  LOAN_STATUS_CONFLICT(HttpStatus.CONFLICT),
  IDEMPOTENCY_KEY_REUSED(HttpStatus.CONFLICT),
  LOAN_MEMBER_NOT_FOUND(HttpStatus.UNPROCESSABLE_CONTENT),
  MEMBER_CARD_NOT_USABLE(HttpStatus.UNPROCESSABLE_CONTENT),
  LOAN_BOOK_NOT_AVAILABLE(HttpStatus.UNPROCESSABLE_CONTENT),
  LOAN_LIMIT_EXCEEDED(HttpStatus.UNPROCESSABLE_CONTENT),
  NO_COPY_AVAILABLE(HttpStatus.UNPROCESSABLE_CONTENT),
  LOAN_OVERDUE(HttpStatus.UNPROCESSABLE_CONTENT),
  LOAN_RENEWAL_LIMIT_EXCEEDED(HttpStatus.UNPROCESSABLE_CONTENT);

  private final HttpStatus status;
}
