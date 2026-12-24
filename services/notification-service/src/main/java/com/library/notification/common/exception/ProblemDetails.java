package com.library.notification.common.exception;

import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Component;

/** Builds every error body, for MVC and for the security filters, in one format. */
@Component
@RequiredArgsConstructor
public class ProblemDetails {

  private final MessageSource messageSource;

  public ProblemDetail create(ErrorCode errorCode, String path) {
    String detail =
        messageSource.getMessage(
            errorCode.messageKey(), null, errorCode.name(), LocaleContextHolder.getLocale());
    ProblemDetail problem = ProblemDetail.forStatusAndDetail(errorCode.status(), detail);
    problem.setInstance(URI.create(path));
    problem.setProperty("errorCode", errorCode.name());
    String traceId = MDC.get("traceId");
    if (traceId != null) {
      problem.setProperty("traceId", traceId);
    }
    return problem;
  }
}
