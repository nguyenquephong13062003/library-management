package com.library.gateway.common.config;

import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

/** Gives every request a correlation ID, passes it on, and writes one log line per request. */
@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter implements WebFilter {

  public static final String HEADER = "X-Correlation-Id";
  private static final String MDC_KEY = "correlationId";

  // The value is written to logs, so anything that could forge a log line is rejected.
  private static final Pattern SAFE_VALUE = Pattern.compile("[A-Za-z0-9._-]{1,64}");

  @Override
  public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
    String received = exchange.getRequest().getHeaders().getFirst(HEADER);
    String correlationId =
        received != null && SAFE_VALUE.matcher(received).matches()
            ? received
            : UUID.randomUUID().toString();
    ServerWebExchange identified =
        exchange
            .mutate()
            .request(request -> request.headers(headers -> headers.set(HEADER, correlationId)))
            .build();
    // Set last, because the called service also returns this header.
    identified
        .getResponse()
        .beforeCommit(() -> {
          identified.getResponse().getHeaders().set(HEADER, correlationId);
          return Mono.empty();
        });
    long startedAt = System.nanoTime();
    return chain
        .filter(identified)
        .doFinally(signal -> logRequest(identified, correlationId, startedAt));
  }

  private static void logRequest(ServerWebExchange exchange, String correlationId, long startedAt) {
    String path = exchange.getRequest().getURI().getPath();
    if (path.startsWith("/actuator/")) {
      return;
    }
    HttpStatusCode status = exchange.getResponse().getStatusCode();
    try (var ignored = MDC.putCloseable(MDC_KEY, correlationId)) {
      log.info(
          "{} {} -> {} in {} ms",
          exchange.getRequest().getMethod(),
          path,
          status == null ? "no status" : status.value(),
          TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt));
    }
  }
}
