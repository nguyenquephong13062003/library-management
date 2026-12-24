package com.library.gateway.common.exception;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import java.net.ConnectException;
import java.net.UnknownHostException;
import java.util.concurrent.TimeoutException;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.support.NotFoundException;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebExceptionHandler;
import reactor.core.publisher.Mono;

/** Turns routing failures into problem details; it runs before Spring Boot's own handler. */
@Slf4j
@Component
@Order(-2)
@RequiredArgsConstructor
public class GatewayErrorHandler implements WebExceptionHandler {

  private final ProblemWriter problemWriter;

  @Override
  public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
    if (exchange.getResponse().isCommitted()) {
      return Mono.error(ex);
    }
    if (isUnavailable(ex)) {
      log.warn(
          "Service behind {} is unavailable: {}", exchange.getRequest().getPath(), ex.toString());
      return problemWriter.write(
          exchange,
          HttpStatus.SERVICE_UNAVAILABLE,
          "DEPENDENCY_UNAVAILABLE",
          "Hệ thống liên quan đang tạm ngưng, hãy thử lại sau");
    }
    if (ex instanceof ResponseStatusException status) {
      HttpStatus resolved = HttpStatus.valueOf(status.getStatusCode().value());
      return resolved == HttpStatus.NOT_FOUND
          ? problemWriter.write(
              exchange, resolved, "RESOURCE_NOT_FOUND", "Không tìm thấy đường dẫn này")
          : problemWriter.write(
              exchange, resolved, "REQUEST_REJECTED", "Yêu cầu không được hỗ trợ");
    }
    log.error("Unhandled exception", ex);
    return problemWriter.write(
        exchange,
        HttpStatus.INTERNAL_SERVER_ERROR,
        "INTERNAL_ERROR",
        "Hệ thống gặp lỗi, hãy thử lại sau");
  }

  private static boolean isUnavailable(Throwable ex) {
    return Stream.iterate(ex, cause -> cause != null, Throwable::getCause)
        .anyMatch(cause ->
            cause instanceof ConnectException
                || cause instanceof UnknownHostException
                || cause instanceof TimeoutException
                || cause instanceof CallNotPermittedException
                || cause instanceof NotFoundException
                || cause instanceof ResponseStatusException status
                    && status.getStatusCode().isSameCodeAs(HttpStatus.GATEWAY_TIMEOUT));
  }
}
