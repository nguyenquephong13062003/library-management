package com.library.member.feature.member.exception;

import com.library.member.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import org.springframework.http.HttpStatus;

@Getter
@Accessors(fluent = true)
@RequiredArgsConstructor
public enum MemberErrorCode implements ErrorCode {
  MEMBER_NOT_FOUND(HttpStatus.NOT_FOUND),
  MEMBER_CARD_NUMBER_EXISTS(HttpStatus.CONFLICT),
  MEMBER_EMAIL_EXISTS(HttpStatus.CONFLICT),
  MEMBER_USER_EXISTS(HttpStatus.CONFLICT),
  MEMBER_CARD_CLOSED(HttpStatus.CONFLICT),
  MEMBER_CARD_STATUS_CONFLICT(HttpStatus.CONFLICT);

  private final HttpStatus status;
}
