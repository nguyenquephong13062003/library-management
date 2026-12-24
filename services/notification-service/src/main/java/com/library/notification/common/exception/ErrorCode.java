package com.library.notification.common.exception;

import org.springframework.http.HttpStatus;

/** A published error. The code is part of the API contract and must never be renamed. */
public interface ErrorCode {

  String name();

  HttpStatus status();

  default String messageKey() {
    return "error." + name();
  }
}
