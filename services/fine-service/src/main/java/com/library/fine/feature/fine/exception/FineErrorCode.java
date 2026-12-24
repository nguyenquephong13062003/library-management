package com.library.fine.feature.fine.exception;

import com.library.fine.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import org.springframework.http.HttpStatus;

@Getter
@Accessors(fluent = true)
@RequiredArgsConstructor
public enum FineErrorCode implements ErrorCode {
  FINE_NOT_FOUND(HttpStatus.NOT_FOUND),
  FINE_POLICY_PERIOD_CONFLICT(HttpStatus.CONFLICT),
  FINE_POLICY_START_IN_PAST(HttpStatus.UNPROCESSABLE_CONTENT);

  private final HttpStatus status;
}
