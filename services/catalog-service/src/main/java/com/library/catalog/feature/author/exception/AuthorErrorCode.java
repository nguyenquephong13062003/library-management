package com.library.catalog.feature.author.exception;

import com.library.catalog.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import org.springframework.http.HttpStatus;

@Getter
@Accessors(fluent = true)
@RequiredArgsConstructor
public enum AuthorErrorCode implements ErrorCode {
  AUTHOR_NOT_FOUND(HttpStatus.NOT_FOUND),
  AUTHOR_IN_USE(HttpStatus.CONFLICT);

  private final HttpStatus status;
}
