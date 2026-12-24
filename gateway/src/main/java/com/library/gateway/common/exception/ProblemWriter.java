package com.library.gateway.common.exception;

import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import tools.jackson.databind.json.JsonMapper;

/** Writes the same error body as the services do. */
@Component
@RequiredArgsConstructor
public class ProblemWriter {

  private final JsonMapper jsonMapper;

  public Mono<Void> write(
      ServerWebExchange exchange, HttpStatus status, String errorCode, String detail) {
    ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
    problem.setInstance(URI.create(exchange.getRequest().getURI().getRawPath()));
    problem.setProperty("errorCode", errorCode);
    ServerHttpResponse response = exchange.getResponse();
    response.setStatusCode(status);
    response.getHeaders().setContentType(MediaType.APPLICATION_PROBLEM_JSON);
    return response.writeWith(
        Mono.fromSupplier(
            () -> response.bufferFactory().wrap(jsonMapper.writeValueAsBytes(problem))));
  }
}
