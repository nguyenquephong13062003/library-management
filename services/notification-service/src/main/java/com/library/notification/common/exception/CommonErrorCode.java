package com.library.notification.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import org.springframework.http.HttpStatus;

@Getter
@Accessors(fluent = true)
@RequiredArgsConstructor
public enum CommonErrorCode implements ErrorCode {
  VALIDATION_FAILED(HttpStatus.BAD_REQUEST),
  UNAUTHENTICATED(HttpStatus.UNAUTHORIZED),
  ACCESS_DENIED(HttpStatus.FORBIDDEN),
  RESOURCE_NOT_FOUND(HttpStatus.NOT_FOUND),
  VERSION_CONFLICT(HttpStatus.CONFLICT),
  DATA_CONFLICT(HttpStatus.CONFLICT),
  DEPENDENCY_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE),
  REQUEST_REJECTED(HttpStatus.BAD_REQUEST),
  INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR);

  private final HttpStatus status;
}
