package com.library.catalog.feature.category.exception;

import com.library.catalog.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import org.springframework.http.HttpStatus;

@Getter
@Accessors(fluent = true)
@RequiredArgsConstructor
public enum CategoryErrorCode implements ErrorCode {
  CATEGORY_NOT_FOUND(HttpStatus.NOT_FOUND),
  CATEGORY_CODE_EXISTS(HttpStatus.CONFLICT);

  private final HttpStatus status;
}
