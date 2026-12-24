package com.library.catalog.feature.book.exception;

import com.library.catalog.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import org.springframework.http.HttpStatus;

@Getter
@Accessors(fluent = true)
@RequiredArgsConstructor
public enum BookErrorCode implements ErrorCode {
  BOOK_NOT_FOUND(HttpStatus.NOT_FOUND),
  BOOK_ISBN_EXISTS(HttpStatus.CONFLICT),
  BOOK_ALREADY_ACTIVE(HttpStatus.CONFLICT),
  BOOK_ALREADY_INACTIVE(HttpStatus.CONFLICT),
  BOOK_REFERENCE_INVALID(HttpStatus.UNPROCESSABLE_CONTENT);

  private final HttpStatus status;
}
