package com.library.inventory.feature.bookcopy.exception;

import com.library.inventory.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import org.springframework.http.HttpStatus;

@Getter
@Accessors(fluent = true)
@RequiredArgsConstructor
public enum BookCopyErrorCode implements ErrorCode {
  BOOK_COPY_NOT_FOUND(HttpStatus.NOT_FOUND),
  BOOK_COPY_BARCODE_EXISTS(HttpStatus.CONFLICT),
  BOOK_COPY_STATUS_CONFLICT(HttpStatus.CONFLICT),
  COPY_RESERVATION_RELEASED(HttpStatus.CONFLICT),
  BOOK_COPY_BOOK_INVALID(HttpStatus.UNPROCESSABLE_CONTENT),
  NO_COPY_AVAILABLE(HttpStatus.UNPROCESSABLE_CONTENT);

  private final HttpStatus status;
}
