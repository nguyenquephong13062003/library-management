package com.library.notification.common.exception;

import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

  private final ProblemDetails problemDetails;

  @ExceptionHandler
  ResponseEntity<ProblemDetail> handleBusiness(BusinessException ex, ServletWebRequest request) {
    return respond(ex.getErrorCode(), request);
  }

  @ExceptionHandler
  ResponseEntity<ProblemDetail> handleSort(InvalidSortException ex, ServletWebRequest request) {
    ProblemDetail problem = create(CommonErrorCode.VALIDATION_FAILED, request);
    problem.setProperty("errors", List.of(new FieldError("sort", ex.getMessage())));
    return ResponseEntity.badRequest().body(problem);
  }

  @ExceptionHandler
  ResponseEntity<ProblemDetail> handleStaleVersion(
      OptimisticLockingFailureException ex, ServletWebRequest request) {
    return respond(CommonErrorCode.VERSION_CONFLICT, request);
  }

  @ExceptionHandler
  ResponseEntity<ProblemDetail> handleIntegrity(
      DataIntegrityViolationException ex, ServletWebRequest request) {
    log.warn("Database constraint rejected a write: {}", ex.getClass().getSimpleName());
    return respond(CommonErrorCode.DATA_CONFLICT, request);
  }

  @ExceptionHandler
  ResponseEntity<ProblemDetail> handleAccessDenied(
      AccessDeniedException ex, ServletWebRequest request) {
    return respond(CommonErrorCode.ACCESS_DENIED, request);
  }

  @ExceptionHandler
  ResponseEntity<ProblemDetail> handleAuthentication(
      AuthenticationException ex, ServletWebRequest request) {
    return respond(CommonErrorCode.UNAUTHENTICATED, request);
  }

  @ExceptionHandler
  ResponseEntity<ProblemDetail> handleUnexpected(Exception ex, ServletWebRequest request) {
    log.error("Unhandled exception", ex);
    return respond(CommonErrorCode.INTERNAL_ERROR, request);
  }

  @Override
  protected ResponseEntity<Object> handleExceptionInternal(
      Exception ex, Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
    ServletWebRequest webRequest = (ServletWebRequest) request;
    if (status.is5xxServerError()) {
      log.error("Unhandled exception", ex);
      return ResponseEntity.internalServerError()
          .body(create(CommonErrorCode.INTERNAL_ERROR, webRequest));
    }
    ProblemDetail problem = create(toErrorCode(status), webRequest);
    problem.setStatus(status.value());
    HttpStatus resolved = HttpStatus.resolve(status.value());
    if (resolved != null) {
      problem.setTitle(resolved.getReasonPhrase());
    }
    List<FieldError> errors = fieldErrors(ex);
    if (!errors.isEmpty()) {
      problem.setProperty("errors", errors);
    }
    return new ResponseEntity<>(problem, headers, status);
  }

  private static ErrorCode toErrorCode(HttpStatusCode status) {
    return switch (status.value()) {
      case 400 -> CommonErrorCode.VALIDATION_FAILED;
      case 404 -> CommonErrorCode.RESOURCE_NOT_FOUND;
      default -> CommonErrorCode.REQUEST_REJECTED;
    };
  }

  private static List<FieldError> fieldErrors(Exception ex) {
    return switch (ex) {
      case MethodArgumentNotValidException invalid ->
          invalid.getBindingResult().getFieldErrors().stream()
              .map(error -> new FieldError(error.getField(), message(error)))
              .toList();
      case HandlerMethodValidationException invalid ->
          invalid.getParameterValidationResults().stream()
              .flatMap(result ->
                  result.getResolvableErrors().stream()
                      .map(error ->
                          new FieldError(
                              result.getMethodParameter().getParameterName(), message(error))))
              .toList();
      default -> List.of();
    };
  }

  private static String message(MessageSourceResolvable error) {
    // A failed type conversion carries Java class names in its default message.
    if (error instanceof org.springframework.validation.FieldError field
        && field.isBindingFailure()) {
      return "has an invalid format";
    }
    return error.getDefaultMessage();
  }

  private ResponseEntity<ProblemDetail> respond(ErrorCode errorCode, ServletWebRequest request) {
    return ResponseEntity.status(errorCode.status()).body(create(errorCode, request));
  }

  private ProblemDetail create(ErrorCode errorCode, ServletWebRequest request) {
    return problemDetails.create(errorCode, request.getRequest().getRequestURI());
  }

  record FieldError(String field, String message) {}
}
