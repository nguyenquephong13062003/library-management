package com.library.notification.common.exception;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {

  private final transient ErrorCode errorCode;

  public BusinessException(ErrorCode errorCode) {
    super(errorCode.name());
    this.errorCode = errorCode;
  }
}
