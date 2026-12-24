package com.library.notification.feature.notification.exception;

import com.library.notification.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import org.springframework.http.HttpStatus;

@Getter
@Accessors(fluent = true)
@RequiredArgsConstructor
public enum NotificationErrorCode implements ErrorCode {
  NOTIFICATION_NOT_FOUND(HttpStatus.NOT_FOUND);

  private final HttpStatus status;
}
