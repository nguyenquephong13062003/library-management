package com.library.notification.common.security;

import com.library.notification.common.exception.CommonErrorCode;
import com.library.notification.common.exception.ErrorCode;
import com.library.notification.common.exception.ProblemDetails;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/** Gives errors raised in the security filters the same body as errors raised in controllers. */
@Component
@RequiredArgsConstructor
public class ProblemSecurityHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

  private final ProblemDetails problemDetails;
  private final JsonMapper jsonMapper;

  @Override
  public void commence(
      HttpServletRequest request, HttpServletResponse response, AuthenticationException ex)
      throws IOException {
    response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
    write(request, response, CommonErrorCode.UNAUTHENTICATED);
  }

  @Override
  public void handle(
      HttpServletRequest request, HttpServletResponse response, AccessDeniedException ex)
      throws IOException {
    write(request, response, CommonErrorCode.ACCESS_DENIED);
  }

  private void write(HttpServletRequest request, HttpServletResponse response, ErrorCode errorCode)
      throws IOException {
    response.setStatus(errorCode.status().value());
    response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
    jsonMapper.writeValue(
        response.getOutputStream(), problemDetails.create(errorCode, request.getRequestURI()));
  }
}
